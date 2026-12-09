package ch.rere232.tobacco.machine;

import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Aging storage: humidor (cigars, sponge or FE), aging barrels (drinks, counts while unloaded) and the wine cellar
 * (FE, 1.5x faster). Behaviour is selected by the machine id.
 */
public class StorageBlockEntity extends MachineBlockEntity {
    private static final int INTERVAL = 20;
    private long lastUpdate = -1;
    private float humidity = 50;

    public StorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORAGE.get(), pos, state);
    }

    private boolean humidor() {
        return spec.id().equals("humidor");
    }

    private boolean cellar() {
        return spec.id().equals("wine_cellar");
    }

    private BarrelWood wood() {
        String id = spec.id();
        if (!id.endsWith("_aging_barrel")) return null;
        return BarrelWood.valueOf(id.substring(0, id.length() - "_aging_barrel".length()).toUpperCase(java.util.Locale.ROOT));
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        if (humidor()) {
            if (slot == spec.inputs() - 1) return stack.is(Items.WET_SPONGE) || stack.is(Items.SPONGE);
            return stack.is(ModTags.CIGARS);
        }
        return stack.is(ModTags.AGEABLE_DRINKS) || (cellar() && stack.is(ModTags.DRINKS));
    }

    @Override
    protected void tickServer() {
        long now = level.getGameTime();
        if (lastUpdate < 0) lastUpdate = now;
        if (now - lastUpdate < INTERVAL) return;
        long elapsed = now - lastUpdate;
        lastUpdate = now;

        if (humidor()) {
            tickHumidor(elapsed);
            status = active ? Status.AGING : Status.TOO_DRY;
        } else if (cellar()) {
            boolean powered = energy != null && energy.consume(energyCost() * (int) elapsed);
            if (powered) ageAll(elapsed * 3 / 2, null);
            else active = false;
            status = !powered ? Status.NO_POWER : active ? Status.AGING : Status.IDLE;
            checkCellarMaster();
        } else {
            // barrels: elapsed includes time spent unloaded (lastUpdate is saved)
            ageAll(elapsed, wood());
            status = active ? Status.AGING : Status.IDLE;
        }
    }

    /** "Maître de chai": a wine cellar entirely filled with grands crus. */
    private void checkCellarMaster() {
        if (owner == null || level.getServer() == null) return;
        for (int i = 0; i < spec.inputs(); i++) {
            if (!items.getStackInSlot(i).is(ch.rere232.tobacco.registry.ModItems.drink("grand_cru"))) return;
        }
        var p = level.getServer().getPlayerList().getPlayer(owner);
        if (p != null) ch.rere232.tobacco.registry.ModTriggers.fire(p, "cellar_master");
    }

    private void tickHumidor(long elapsed) {
        boolean powered = energy != null && energy.consume(energyCost() * (int) elapsed);
        int sponge = spec.inputs() - 1;
        if (powered) {
            humidity = 68;
        } else {
            humidity = Math.max(0, humidity - 0.02f * elapsed / 20f);
            if (humidity < 60 && items.getStackInSlot(sponge).is(Items.WET_SPONGE)) {
                items.setStackInSlot(sponge, new ItemStack(Items.SPONGE));
                humidity = 75;
            }
        }
        active = humidity >= 60 && humidity <= 75;
        if (!active) return;
        for (int i = 0; i < sponge; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (s.isEmpty()) continue;
            ItemStack aged = AgingRules.ageCigar(s.copy(), elapsed);
            items.setStackInSlot(i, aged);
        }
    }

    private void ageAll(long ticks, BarrelWood wood) {
        active = false;
        for (int i = 0; i < spec.inputs(); i++) {
            ItemStack s = items.getStackInSlot(i);
            if (s.isEmpty() || !s.is(ModTags.AGEABLE_DRINKS)) continue;
            items.setStackInSlot(i, AgingRules.ageDrink(s.copy(), ticks, wood));
            active = true;
        }
    }

    @Override
    protected int extraData(int index) {
        return index == 0 ? Math.round(humidity) : humidor() ? 1 : 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("LastUpdate", lastUpdate);
        tag.putFloat("Humidity", humidity);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastUpdate = tag.contains("LastUpdate") ? tag.getLong("LastUpdate") : -1;
        humidity = tag.contains("Humidity") ? tag.getFloat("Humidity") : 50;
    }
}
