package ch.rere232.tobacco.block;

import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the seed grades of a planted tobacco. */
public class TobaccoCropBlockEntity extends BlockEntity {
    private Genetics genetics = Genetics.DEFAULT;

    public TobaccoCropBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOBACCO_CROP.get(), pos, state);
    }

    public Genetics genetics() {
        return genetics;
    }

    public void setGenetics(Genetics g) {
        genetics = g;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        Genetics.CODEC.encodeStart(NbtOps.INSTANCE, genetics).result().ifPresent(t -> tag.put("Genetics", t));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Genetics")) {
            genetics = Genetics.CODEC.parse(NbtOps.INSTANCE, tag.get("Genetics")).result().orElse(Genetics.DEFAULT);
        }
    }
}
