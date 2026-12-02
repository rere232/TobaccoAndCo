package ch.rere232.tobacco.machine;

import ch.rere232.tobacco.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Each cable segment buffers 1 000 FE and pushes it on every tick: to machines first, then to emptier cables.
 * Simple, and cheap enough for the "no heavy per-tick work" performance rule.
 */
public class CableBlockEntity extends BlockEntity {
    public static final int THROUGHPUT = 1000;
    private final EnergyStorage energy = new EnergyStorage(THROUGHPUT, THROUGHPUT, THROUGHPUT);

    public CableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CABLE.get(), pos, state);
    }

    public IEnergyStorage energy() {
        return energy;
    }

    void tick() {
        if (energy.getEnergyStored() <= 0 || level == null) return;
        // machines and batteries first
        for (Direction d : Direction.values()) {
            if (energy.getEnergyStored() <= 0) return;
            BlockPos n = worldPosition.relative(d);
            if (level.getBlockEntity(n) instanceof CableBlockEntity) continue;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, n, d.getOpposite());
            if (target != null && target.canReceive()) {
                int moved = target.receiveEnergy(energy.extractEnergy(THROUGHPUT, true), false);
                energy.extractEnergy(moved, false);
            }
        }
        // then balance with neighbouring cables
        for (Direction d : Direction.values()) {
            if (level.getBlockEntity(worldPosition.relative(d)) instanceof CableBlockEntity other) {
                int diff = energy.getEnergyStored() - other.energy.getEnergyStored();
                if (diff > 1) {
                    int moved = other.energy.receiveEnergy(diff / 2, false);
                    energy.extractEnergy(moved, false);
                }
            }
        }
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Energy", energy.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Energy")) energy.deserializeNBT(registries, tag.get("Energy"));
    }
}
