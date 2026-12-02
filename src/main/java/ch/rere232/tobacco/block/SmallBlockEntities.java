package ch.rere232.tobacco.block;

import ch.rere232.tobacco.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Tiny block entities: ashtray and liquid tank. */
public final class SmallBlockEntities {
    private SmallBlockEntities() {}

    /** Ashtray: collects butts and ash, which come back out as ash (weak fertiliser). */
    public static class Ashtray extends BlockEntity {
        public static final int CAPACITY = 64;
        private int contents;

        public Ashtray(BlockPos pos, BlockState state) {
            super(ModBlockEntities.ASHTRAY.get(), pos, state);
        }

        public int contents() {
            return contents;
        }

        /** Returns how many were accepted. */
        public int add(int n) {
            int accepted = Math.min(n, CAPACITY - contents);
            contents += accepted;
            setChanged();
            return accepted;
        }

        public int takeAll() {
            int n = contents;
            contents = 0;
            setChanged();
            return n;
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putInt("Contents", contents);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            contents = tag.getInt("Contents");
        }
    }

    /** Liquid tank: 16 buckets of any fluid, works with other mods' pipes. */
    public static class Tank extends BlockEntity {
        public static final int CAPACITY = 16000;
        private final FluidTank tank = new FluidTank(CAPACITY) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                if (level != null) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        };

        public Tank(BlockPos pos, BlockState state) {
            super(ModBlockEntities.TANK.get(), pos, state);
        }

        public FluidTank tank() {
            return tank;
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            tank.readFromNBT(registries, tag.getCompound("Tank"));
        }
    }
}
