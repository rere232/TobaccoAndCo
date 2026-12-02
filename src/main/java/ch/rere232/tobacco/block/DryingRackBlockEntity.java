package ch.rere232.tobacco.block;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DryingRackBlockEntity extends BlockEntity {
    public static final int SLOTS = 4;
    private static final int WORK_INTERVAL = 20;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final int[] progress = new int[SLOTS];
    private final int[] rainExposure = new int[SLOTS];

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRYING_RACK.get(), pos, state);
    }

    /** Green tobacco leaves dry into dried leaves; sprouted barley dries into malt (section 13). */
    public static boolean canDry(ItemStack stack) {
        return stack.is(ModItems.GREEN_TOBACCO_LEAF.get()) || stack.is(ModItems.SPROUTED_BARLEY.get());
    }

    private static ItemStack dried(ItemStack stack) {
        return stack.is(ModItems.SPROUTED_BARLEY.get()) ? new ItemStack(ModItems.MALT.get())
                : stack.transmuteCopy(ModItems.DRIED_TOBACCO_LEAF.get(), 1);
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    /** Places one leaf from {@code stack} in the first free slot. */
    public boolean insert(ItemStack stack) {
        for (int i = 0; i < SLOTS; i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, stack.split(1));
                progress[i] = 0;
                rainExposure[i] = 0;
                markUpdated();
                return true;
            }
        }
        return false;
    }

    /** Removes a finished leaf first, otherwise the last placed one. */
    public ItemStack extract() {
        for (int i = 0; i < SLOTS; i++) {
            if (!items.get(i).isEmpty() && !canDry(items.get(i))) return take(i);
        }
        for (int i = SLOTS - 1; i >= 0; i--) {
            if (!items.get(i).isEmpty()) return take(i);
        }
        return ItemStack.EMPTY;
    }

    private ItemStack take(int i) {
        ItemStack stack = items.get(i);
        items.set(i, ItemStack.EMPTY);
        progress[i] = 0;
        rainExposure[i] = 0;
        markUpdated();
        return stack;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        if (level.getGameTime() % WORK_INTERVAL == 0) {
            rack.work(level, pos, WORK_INTERVAL);
        }
    }

    /** Advances drying (or rain exposure) of every leaf by {@code ticks}. */
    public void work(Level level, BlockPos pos, int ticks) {
        boolean rained = level.isRainingAt(pos.above());
        int dryTime = TobaccoConfig.DRYING_TIME.getAsInt();
        int moldTicks = TobaccoConfig.RAIN_MOLD_SECONDS.getAsInt() * 20;
        boolean changed = false;

        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = items.get(i);
            if (!canDry(stack)) continue;

            if (rained) {
                rainExposure[i] += ticks;
                if (moldTicks > 0 && rainExposure[i] >= moldTicks && stack.is(ModItems.GREEN_TOBACCO_LEAF.get())) {
                    items.set(i, new ItemStack(ModItems.MOLDY_TOBACCO_LEAF.get()));
                    progress[i] = 0;
                    changed = true;
                }
                continue;
            }

            progress[i] += ticks;
            if (progress[i] >= dryTime) {
                // Keep quality, variety and grades from the green leaf.
                items.set(i, dried(stack));
                progress[i] = 0;
                rainExposure[i] = 0;
                changed = true;
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.WHITE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                            4, 0.25, 0.05, 0.25, 0.01);
                }
            }
        }

        if (changed) {
            level.playSound(null, pos, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.BLOCKS, 0.6f, 1.4f);
            markUpdated();
        } else {
            setChanged();
        }
    }

    private void markUpdated() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, true, registries);
        tag.putIntArray("Progress", progress);
        tag.putIntArray("Rain", rainExposure);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        copyInto(tag.getIntArray("Progress"), progress);
        copyInto(tag.getIntArray("Rain"), rainExposure);
    }

    private static void copyInto(int[] from, int[] to) {
        java.util.Arrays.fill(to, 0);
        System.arraycopy(from, 0, to, 0, Math.min(from.length, to.length));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, items, true, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
