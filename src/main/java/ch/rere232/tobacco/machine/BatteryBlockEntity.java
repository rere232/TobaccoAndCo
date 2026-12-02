package ch.rere232.tobacco.machine;

import org.jetbrains.annotations.Nullable;

import ch.rere232.tobacco.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Battery: 500 000 FE. Receives on every side, outputs through its front. Comparator reads the charge. */
public class BatteryBlockEntity extends MachineBlockEntity {
    private int lastSignal = -1;

    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BATTERY.get(), pos, state);
    }

    private Direction front() {
        return getBlockState().getValue(MachineBlock.FACING);
    }

    @Override
    protected void tickServer() {
        if (redstoneAllows()) pushEnergy(level, worldPosition, energy, 1000, front());
        int signal = comparatorSignal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Nullable
    @Override
    public IEnergyStorage energyCap(@Nullable Direction side) {
        if (side == null) return energy;
        return side == front() ? EnergyViews.extractOnly(energy) : EnergyViews.receiveOnly(energy);
    }
}
