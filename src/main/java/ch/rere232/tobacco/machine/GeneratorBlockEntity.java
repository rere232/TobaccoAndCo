package ch.rere232.tobacco.machine;

import org.jetbrains.annotations.Nullable;

import ch.rere232.tobacco.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Combustion generator: +40 FE/t from any furnace fuel (dried tobacco stalks included), pushes to neighbours. */
public class GeneratorBlockEntity extends MachineBlockEntity {
    public static final int FE_PER_TICK = 40;
    private int burn;
    private int burnMax;

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING) > 0;
    }

    @Override
    protected void tickServer() {
        boolean wasActive = active;
        if (burn <= 0 && redstoneAllows() && energy.getEnergyStored() < energy.getMaxEnergyStored()) {
            ItemStack fuel = items.getStackInSlot(0);
            int time = fuel.getBurnTime(RecipeType.SMELTING);
            if (time > 0) {
                ItemStack remainder = fuel.getCraftingRemainingItem();
                items.extractItem(0, 1, false);
                if (!remainder.isEmpty() && items.getStackInSlot(0).isEmpty()) items.setStackInSlot(0, remainder);
                burn = burnMax = time;
            }
        }
        active = burn > 0;
        if (burn > 0) {
            burn--;
            energy.set(energy.getEnergyStored() + FE_PER_TICK);
            setChanged();
        }
        status = burn > 0 ? Status.WORKING : energy.getEnergyStored() >= energy.getMaxEnergyStored() ? Status.ENERGY_FULL
                : !redstoneAllows() ? Status.REDSTONE : Status.NO_FUEL;
        pushEnergy(level, worldPosition, energy, 1000, null);
        if (wasActive != active) level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.ACTIVE, active), 3);
    }

    @Override
    protected int extraData(int index) {
        return burnMax <= 0 ? 0 : burn * 1000 / burnMax;
    }

    @Nullable
    @Override
    public IEnergyStorage energyCap(@Nullable Direction side) {
        return EnergyViews.extractOnly(energy);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Burn", burn);
        tag.putInt("BurnMax", burnMax);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        burn = tag.getInt("Burn");
        burnMax = tag.getInt("BurnMax");
    }
}
