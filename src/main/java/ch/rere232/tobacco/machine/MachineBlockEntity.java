package ch.rere232.tobacco.machine;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.recipe.ComponentCopy;
import ch.rere232.tobacco.recipe.ProcessingRecipe;
import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Generic processing machine driven by a {@link MachineSpec} and {@link ProcessingRecipe}s.
 * Common FE rules (section 4): redstone control, configurable faces, speed / efficiency modules,
 * pauses without energy while keeping progress.
 */
public class MachineBlockEntity extends BlockEntity implements MenuProvider {
    public enum Redstone { ALWAYS, HIGH, LOW }

    public enum Face {
        NONE, INPUT, OUTPUT, BOTH;
        boolean in() { return this == INPUT || this == BOTH; }
        boolean out() { return this == OUTPUT || this == BOTH; }
    }

    /** Shown on the machine screen: what the machine is doing, or why it is stalled. */
    public enum Status {
        NONE, IDLE, WORKING, NO_POWER, NO_HEAT, NO_SUN, REDSTONE, OUTPUT_FULL, CRANK, NO_FUEL, ENERGY_FULL, AGING, TOO_DRY;

        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final int BUTTON_REDSTONE = 0;
    public static final int BUTTON_FACE_BASE = 1; // 1..6
    public static final int BUTTON_CRANK = 10;
    public static final int DATA_SIZE = 13;

    protected final MachineSpec spec;
    protected final ItemStackHandler items;
    @Nullable protected final Energy energy;
    @Nullable protected final FluidTank water;
    protected float progress;
    protected int maxProgress;
    protected Redstone redstone = Redstone.ALWAYS;
    protected final Face[] faces = new Face[6];
    protected boolean dirty = true;
    @Nullable protected RecipeHolder<ProcessingRecipe> current;
    protected boolean active;
    protected Status status = Status.NONE;
    /** True while every input of the current batch arrived through automation (hoppers, pipes). */
    protected boolean automated = true;
    @Nullable protected UUID owner;
    private final IItemHandler[] sided = new IItemHandler[6];

    public class Energy extends EnergyStorage {
        Energy(int capacity) {
            super(capacity, Math.max(1000, capacity / 10), Math.max(1000, capacity / 10));
        }

        public void set(int value) {
            this.energy = Math.clamp(value, 0, capacity);
        }

        public boolean consume(int amount) {
            if (energy < amount) return false;
            energy -= amount;
            return true;
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int r = super.receiveEnergy(toReceive, simulate);
            if (r > 0 && !simulate) setChanged();
            return r;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int r = super.extractEnergy(toExtract, simulate);
            if (r > 0 && !simulate) setChanged();
            return r;
        }
    }

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case 0 -> maxProgress <= 0 ? 0 : (int) Math.min(1000, progress * 1000 / maxProgress);
                case 1 -> energy == null ? 0 : energy.getEnergyStored() & 0xFFFF;
                case 2 -> energy == null ? 0 : energy.getEnergyStored() >>> 16;
                case 3 -> energy == null ? 0 : energy.getMaxEnergyStored() & 0xFFFF;
                case 4 -> energy == null ? 0 : energy.getMaxEnergyStored() >>> 16;
                case 5 -> water == null ? 0 : water.getFluidAmount();
                case 6 -> water == null ? 0 : water.getCapacity();
                case 7 -> redstone.ordinal();
                case 8 -> packFaces();
                case 9 -> extraData(0);
                case 10 -> extraData(1);
                case 11 -> active ? 1 : 0;
                case 12 -> status.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int i, int v) {}

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    public MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.spec = ((MachineBlock) state.getBlock()).spec();
        this.items = new ItemStackHandler(spec.totalSlots()) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                if (slot < spec.inputs() || slot >= spec.inputs() + spec.outputs()) dirty = true;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (slot >= spec.inputs() + spec.outputs()) {
                    return stack.is(ModItems.SPEED_MODULE.get()) || stack.is(ModItems.EFFICIENCY_MODULE.get());
                }
                return MachineBlockEntity.this.isItemValid(slot, stack);
            }
        };
        this.energy = spec.usesEnergy() ? new Energy(spec.buffer()) : null;
        this.water = spec.water() > 0 ? new FluidTank(spec.water(), fs -> fs.is(Fluids.WATER)) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                dirty = true;
            }
        } : null;
        for (Direction d : Direction.values()) {
            faces[d.get3DDataValue()] = d == Direction.UP ? Face.INPUT : d == Direction.DOWN ? Face.OUTPUT : Face.BOTH;
        }
    }

    public MachineSpec spec() { return spec; }
    public ItemStackHandler items() { return items; }
    @Nullable public Energy energy() { return energy; }
    @Nullable public FluidTank water() { return water; }
    public ContainerData data() { return data; }
    public boolean isActive() { return active; }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
    }

    @Nullable public UUID owner() { return owner; }

    /**
     * Direct interaction before the GUI opens (vending machine, beer tap...). Return true when handled.
     * {@code held} is empty for an empty-hand click.
     */
    public boolean use(Player player, net.minecraft.world.InteractionHand hand, ItemStack held) {
        return false;
    }

    /** Debug summary (GameTests, Jade). */
    public String debugState() {
        return "recipe=" + (current == null ? "none" : current.id()) + " progress=" + progress + "/" + maxProgress + " active=" + active
                + " energy=" + (energy == null ? "-" : energy.getEnergyStored()) + " water=" + (water == null ? "-" : water.getFluidAmount());
    }

    /** Comparator output: energy level for storage blocks, inventory fill otherwise. */
    public int comparatorSignal() {
        if (spec.inputs() + spec.outputs() == 0 && energy != null) {
            return energy.getMaxEnergyStored() == 0 ? 0 : Math.round(15f * energy.getEnergyStored() / energy.getMaxEnergyStored());
        }
        return net.neoforged.neoforge.items.ItemHandlerHelper.calcRedstoneFromInventory(items);
    }

    /** Override for slot restrictions. */
    protected boolean isItemValid(int slot, ItemStack stack) {
        return slot < spec.inputs();
    }

    /** Extra synced values for subclasses (index 0 / 1). */
    protected int extraData(int index) {
        return 0;
    }

    // ------------------------------------------------------------------ capabilities

    public IItemHandler sidedItems(@Nullable Direction side) {
        if (side == null) return items;
        int i = side.get3DDataValue();
        if (sided[i] == null) sided[i] = new SidedItemHandler(this, side);
        return sided[i];
    }

    @Nullable
    public IEnergyStorage energyCap(@Nullable Direction side) {
        return energy;
    }

    @Nullable
    public IFluidHandler fluidCap(@Nullable Direction side) {
        return water;
    }

    public Face face(Direction d) {
        return faces[d.get3DDataValue()];
    }

    /** A player touching the machine breaks the "no intervention" chain (advancement Chaîne de production). */
    public void onPlayerInteraction() {
        automated = false;
    }

    private int packFaces() {
        int v = 0;
        for (int i = 0; i < 6; i++) v |= faces[i].ordinal() << (i * 2);
        return v;
    }

    // ------------------------------------------------------------------ logic

    protected ProcessingRecipe.Input recipeInput() {
        List<ItemStack> in = new ArrayList<>(spec.inputs());
        for (int i = 0; i < spec.inputs(); i++) in.add(items.getStackInSlot(i));
        return new ProcessingRecipe.Input(spec.id(), in, water == null ? 0 : water.getFluidAmount());
    }

    @Nullable
    protected RecipeHolder<ProcessingRecipe> findRecipe() {
        if (level == null) return null;
        return ProcessingRecipe.find(level, recipeInput()).orElse(null);
    }

    protected boolean redstoneAllows() {
        if (level == null) return false;
        boolean powered = level.hasNeighborSignal(worldPosition);
        return switch (redstone) {
            case ALWAYS -> true;
            case HIGH -> powered;
            case LOW -> !powered;
        };
    }

    protected int speedModules() {
        return countModule(ModItems.SPEED_MODULE.get());
    }

    protected int efficiencyModules() {
        return countModule(ModItems.EFFICIENCY_MODULE.get());
    }

    private int countModule(net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = spec.inputs() + spec.outputs(); i < spec.totalSlots(); i++) {
            if (items.getStackInSlot(i).is(item)) n++;
        }
        return n;
    }

    protected int energyCost() {
        double cost = spec.fePerTick() * TobaccoConfig.FE_COST_MULTIPLIER.get();
        cost *= Math.pow(3, speedModules());
        cost *= Math.pow(0.7, efficiencyModules());
        return (int) Math.ceil(cost);
    }

    protected float speedMultiplier() {
        return (float) Math.pow(2, speedModules());
    }

    public static boolean isHotAndHumid(Level level, BlockPos pos) {
        Biome biome = level.getBiome(pos).value();
        return biome.getBaseTemperature() >= 0.95f && biome.hasPrecipitation();
    }

    public static boolean hasHeat(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.is(BlockTags.CAMPFIRES)) return CampfireBlock.isLitCampfire(below);
        return below.is(BlockTags.FIRE) || below.is(Blocks.LAVA) || below.is(Blocks.MAGMA_BLOCK);
    }

    protected boolean isSunny() {
        return level != null && level.isDay() && !level.isRaining() && level.canSeeSky(worldPosition.above());
    }

    /** Progress gained this tick from non-manual sources (0 = stalled). */
    protected float autoRate() {
        if (level == null) return 0;
        float base = spec.speed();
        return switch (spec.power()) {
            case MANUAL -> 0;
            case PASSIVE -> base * (spec.biomeBonus() && isHotAndHumid(level, worldPosition) ? 1.5f : 1f);
            case POWERED, MANUAL_OR_POWER -> usePower() ? base * speedMultiplier() : 0;
            case FIRE_OR_POWER -> hasHeat(level, worldPosition) ? base : usePower() ? base * speedMultiplier() : 0;
            case SUN -> isSunny() ? base : 0;
            case SUN_OR_POWER -> usePower() ? base * 2 * speedMultiplier() : isSunny() ? base : 0;
        };
    }

    /** Why {@link #autoRate()} returned 0 although a recipe is ready. */
    protected Status stallReason() {
        return switch (spec.power()) {
            case MANUAL, MANUAL_OR_POWER -> Status.CRANK;
            case POWERED -> Status.NO_POWER;
            case FIRE_OR_POWER -> Status.NO_HEAT;
            case SUN, SUN_OR_POWER -> Status.NO_SUN;
            case PASSIVE -> Status.IDLE;
        };
    }

    private boolean usePower() {
        return energy != null && energy.consume(energyCost());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) {
        be.tickServer();
    }

    protected void tickServer() {
        boolean wasActive = active;
        active = false;
        if (!redstoneAllows()) {
            status = Status.REDSTONE;
        } else {
            if (dirty) refreshRecipe();
            if (current == null) {
                status = Status.IDLE;
            } else if (!canOutput(current.value())) {
                status = Status.OUTPUT_FULL;
            } else {
                float rate = autoRate();
                if (rate > 0) {
                    status = Status.WORKING;
                    progress += rate;
                    active = true;
                    if (progress >= maxProgress) craft();
                } else {
                    status = stallReason();
                }
            }
        }
        if (wasActive != active) {
            setChanged();
            if (getBlockState().hasProperty(MachineBlock.ACTIVE)) {
                level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.ACTIVE, active), 3);
            }
        }
    }

    protected void refreshRecipe() {
        dirty = false;
        RecipeHolder<ProcessingRecipe> found = findRecipe();
        boolean same = found != null && current != null && found.id().equals(current.id());
        if (!same) progress = 0;
        current = found;
        maxProgress = found == null ? 0 : found.value().time();
    }

    /** Manual work (crank button or sneak-click). Returns true if progress was made. */
    public boolean crank(Player player) {
        if (spec.power() != MachineSpec.Power.MANUAL && spec.power() != MachineSpec.Power.MANUAL_OR_POWER) return false;
        if (dirty) refreshRecipe();
        if (current == null || !canOutput(current.value())) return false;
        progress += 20 * spec.speed();
        automated = false;
        if (progress >= maxProgress) craft();
        setChanged();
        return true;
    }

    protected boolean canOutput(ProcessingRecipe recipe) {
        List<ItemStack> outs = new ArrayList<>();
        for (ProcessingRecipe.Output o : recipe.outputs()) outs.add(o.stack());
        return fits(outs);
    }

    protected boolean fits(List<ItemStack> outs) {
        ItemStack[] sim = new ItemStack[spec.outputs()];
        for (int i = 0; i < sim.length; i++) sim[i] = items.getStackInSlot(spec.inputs() + i).copy();
        for (ItemStack o : outs) {
            int left = o.getCount();
            for (int i = 0; i < sim.length && left > 0; i++) {
                if (sim[i].isEmpty()) {
                    sim[i] = o.copyWithCount(Math.min(left, o.getMaxStackSize()));
                    left -= sim[i].getCount();
                } else if (ItemStack.isSameItemSameComponents(sim[i], o) && sim[i].getCount() < sim[i].getMaxStackSize()) {
                    int add = Math.min(left, sim[i].getMaxStackSize() - sim[i].getCount());
                    sim[i].grow(add);
                    left -= add;
                }
            }
            if (left > 0) return false;
        }
        return true;
    }

    protected void craft() {
        if (current == null || level == null) return;
        ProcessingRecipe recipe = current.value();
        ProcessingRecipe.Input input = recipeInput();
        int[] slots = recipe.allocate(input);
        if (slots == null) {
            dirty = true;
            progress = 0;
            return;
        }
        List<ItemStack> outs = recipe.roll(input, level.random);
        int bonus = spec.qualityBonus() + (spec.biomeBonus() && isHotAndHumid(level, worldPosition) ? 1 : 0);
        if (bonus > 0 && !outs.isEmpty()) ComponentCopy.raiseQuality(outs.getFirst(), bonus);
        postProcess(outs);
        for (int k = 0; k < slots.length; k++) {
            ItemStack in = items.getStackInSlot(slots[k]);
            ItemStack remainder = in.getCraftingRemainingItem();
            items.extractItem(slots[k], recipe.inputs().get(k).count(), false);
            if (!remainder.isEmpty()) outs.add(remainder);
        }
        if (water != null && recipe.water() > 0) water.drain(recipe.water(), IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack o : outs) insertOutput(o);
        onCrafted(outs);
        progress = 0;
        dirty = true;
    }

    /** Hook to modify outputs (still cut, column quality cap...). */
    protected void postProcess(List<ItemStack> outputs) {}

    /** Hook after a craft (advancements). */
    protected void onCrafted(List<ItemStack> outputs) {
        MachineEvents.onCrafted(this, outputs, automated);
        automated = true;
    }

    /** Puts a result in the output slots (bypassing the slot filter that stops players and hoppers inserting there). */
    protected void insertOutput(ItemStack stack) {
        ItemStack left = stack.copy();
        for (int i = spec.inputs(); i < spec.inputs() + spec.outputs() && !left.isEmpty(); i++) {
            ItemStack cur = items.getStackInSlot(i);
            if (cur.isEmpty()) {
                int n = Math.min(left.getCount(), left.getMaxStackSize());
                items.setStackInSlot(i, left.split(n));
            } else if (ItemStack.isSameItemSameComponents(cur, left) && cur.getCount() < cur.getMaxStackSize()) {
                int n = Math.min(left.getCount(), cur.getMaxStackSize() - cur.getCount());
                items.setStackInSlot(i, cur.copyWithCount(cur.getCount() + n));
                left.shrink(n);
            }
        }
        if (!left.isEmpty() && level != null) {
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, left);
        }
    }

    public void handleButton(Player player, int id) {
        if (id == BUTTON_REDSTONE) {
            redstone = Redstone.values()[(redstone.ordinal() + 1) % Redstone.values().length];
        } else if (id >= BUTTON_FACE_BASE && id < BUTTON_FACE_BASE + 6) {
            int f = id - BUTTON_FACE_BASE;
            faces[f] = Face.values()[(faces[f].ordinal() + 1) % Face.values().length];
            sided[f] = null;
            if (level != null) level.invalidateCapabilities(worldPosition);
        } else if (id == BUTTON_CRANK) {
            crank(player);
        }
        setChanged();
    }

    public List<ItemStack> drops() {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < items.getSlots(); i++) {
            if (!items.getStackInSlot(i).isEmpty()) list.add(items.getStackInSlot(i));
        }
        return list;
    }

    // ------------------------------------------------------------------ menu

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        onPlayerInteraction();
        return new MachineMenu(id, inventory, this);
    }

    // ------------------------------------------------------------------ save

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", items.serializeNBT(registries));
        if (energy != null) tag.put("Energy", energy.serializeNBT(registries));
        if (water != null) tag.put("Water", water.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("Progress", progress);
        tag.putInt("Redstone", redstone.ordinal());
        tag.putInt("Faces", packFaces());
        tag.putBoolean("Automated", automated);
        if (owner != null) tag.putUUID("Owner", owner);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Items")) items.deserializeNBT(registries, tag.getCompound("Items"));
        if (energy != null && tag.contains("Energy")) energy.deserializeNBT(registries, tag.get("Energy"));
        if (water != null && tag.contains("Water")) water.readFromNBT(registries, tag.getCompound("Water"));
        progress = tag.getFloat("Progress");
        redstone = Redstone.values()[Math.clamp(tag.getInt("Redstone"), 0, 2)];
        if (tag.contains("Faces")) {
            int v = tag.getInt("Faces");
            for (int i = 0; i < 6; i++) faces[i] = Face.values()[(v >> (i * 2)) & 3];
        }
        automated = !tag.contains("Automated") || tag.getBoolean("Automated");
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        dirty = true;
        // keep progress across reloads: refreshRecipe keeps it when the same recipe is found
        current = null;
        keepProgressOnLoad = true;
    }

    private boolean keepProgressOnLoad;

    @Override
    public void onLoad() {
        super.onLoad();
        if (keepProgressOnLoad && level != null && !level.isClientSide) {
            float saved = progress;
            refreshRecipe();
            if (current != null) progress = saved;
            keepProgressOnLoad = false;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    protected void sync() {
        setChanged();
        if (level instanceof ServerLevel) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    /** Pushes energy to neighbouring receivers (generators, batteries, cables). */
    public static int pushEnergy(Level level, BlockPos pos, IEnergyStorage source, int max, @Nullable Direction only) {
        int sent = 0;
        for (Direction d : Direction.values()) {
            if (only != null && d != only) continue;
            if (source.getEnergyStored() <= 0) break;
            IEnergyStorage target = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, pos.relative(d), d.getOpposite());
            if (target == null || !target.canReceive()) continue;
            int offer = source.extractEnergy(Math.min(max - sent, source.getEnergyStored()), true);
            int accepted = target.receiveEnergy(offer, false);
            source.extractEnergy(accepted, false);
            sent += accepted;
            if (sent >= max) break;
        }
        return sent;
    }

}
