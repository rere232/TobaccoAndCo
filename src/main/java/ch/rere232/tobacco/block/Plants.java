package ch.rere232.tobacco.block;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Alcohol-branch crops and wild plants (section 13), plus mint. */
public final class Plants {
    private Plants() {}

    /** Farmland crop with 8 stages: barley, wormwood, anise. */
    public static class SimpleCrop extends CropBlock {
        private final Supplier<? extends Item> seeds;

        public SimpleCrop(Properties p, Supplier<? extends Item> seeds) {
            super(p);
            this.seeds = seeds;
        }

        @Override
        protected ItemLike getBaseSeedId() {
            return seeds.get();
        }
    }

    /** Rice: planted on dirt / farmland / mud under one block of water. */
    public static class Rice extends CropBlock implements SimpleWaterloggedBlock {
        public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
        private final Supplier<? extends Item> seeds;

        public Rice(Properties p, Supplier<? extends Item> seeds) {
            super(p);
            this.seeds = seeds;
            registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(WATERLOGGED, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(AGE, WATERLOGGED);
        }

        @Override
        protected ItemLike getBaseSeedId() {
            return seeds.get();
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return state.is(BlockTags.DIRT) || state.is(net.minecraft.world.level.block.Blocks.FARMLAND) || state.is(net.minecraft.world.level.block.Blocks.CLAY);
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            BlockPos below = pos.below();
            return mayPlaceOn(level.getBlockState(below), level, below) && level.getFluidState(pos).is(FluidTags.WATER);
        }

        @Nullable
        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
            if (!fluid.is(FluidTags.WATER) || !fluid.isSource()) return null;
            return defaultBlockState().setValue(WATERLOGGED, true);
        }

        @Override
        protected FluidState getFluidState(BlockState state) {
            return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
        }

        @Override
        protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos nPos) {
            if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            return super.updateShape(state, dir, neighbor, level, pos, nPos);
        }

        @Override
        public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, net.minecraft.world.level.material.Fluid fluid) {
            return false;
        }
    }

    /** Agave: grows on sand in 4 days, harvested for its heart (piña). */
    public static class Agave extends CropBlock {
        public static final IntegerProperty AGE3 = BlockStateProperties.AGE_3;
        private final Supplier<? extends Item> seeds;

        public Agave(Properties p, Supplier<? extends Item> seeds) {
            super(p);
            this.seeds = seeds;
        }

        @Override
        protected IntegerProperty getAgeProperty() {
            return AGE3;
        }

        @Override
        public int getMaxAge() {
            return 3;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(AGE3);
        }

        @Override
        protected ItemLike getBaseSeedId() {
            return seeds.get();
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return state.is(BlockTags.SAND);
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            // ~4 in-game days for 3 stages
            if (getAge(state) < getMaxAge() && random.nextInt(11) == 0) {
                level.setBlock(pos, state.setValue(AGE3, getAge(state) + 1), 2);
            }
        }
    }

    /** Bush with 4 stages, harvested by right-click (juniper, mint). Mint slowly spreads in humid places. */
    public static class HarvestBush extends BushBlock implements BonemealableBlock {
        public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
        public static final MapCodec<HarvestBush> CODEC = simpleCodec(p -> new HarvestBush(p, () -> net.minecraft.world.item.Items.AIR, false));
        private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 13, 14);
        private final Supplier<? extends Item> crop;
        private final boolean spreads;

        public HarvestBush(Properties p, Supplier<? extends Item> crop, boolean spreads) {
            super(p);
            this.crop = crop;
            this.spreads = spreads;
            registerDefaultState(stateDefinition.any().setValue(AGE, 0));
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(AGE);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE;
        }

        @Override
        protected boolean isRandomlyTicking(BlockState state) {
            return true;
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            int age = state.getValue(AGE);
            if (age < 3 && level.getRawBrightness(pos.above(), 0) >= 9 && random.nextInt(5) == 0) {
                level.setBlock(pos, state.setValue(AGE, age + 1), 2);
            } else if (spreads && age == 3 && random.nextInt(25) == 0) {
                BlockPos t = pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                if (level.isEmptyBlock(t) && mayPlaceOn(level.getBlockState(t.below()), level, t.below())) {
                    level.setBlockAndUpdate(t, defaultBlockState());
                }
            }
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            int age = state.getValue(AGE);
            if (age < 2) return InteractionResult.PASS;
            if (!level.isClientSide) {
                popResource(level, pos, new ItemStack(crop.get(), 1 + level.random.nextInt(2) + (age == 3 ? 1 : 0)));
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1f, 0.9f + level.random.nextFloat() * 0.2f);
                level.setBlock(pos, state.setValue(AGE, 1), 2);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
            return new ItemStack(crop.get());
        }

        @Override
        public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
            return state.getValue(AGE) < 3;
        }

        @Override
        public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
            return true;
        }

        @Override
        public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
            level.setBlock(pos, state.setValue(AGE, Math.min(3, state.getValue(AGE) + 1)), 2);
        }
    }

    /** Wild plant found in the world; drops come from its loot table. */
    public static class Wild extends BushBlock {
        public static final MapCodec<Wild> CODEC = simpleCodec(Wild::new);
        private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 12, 14);

        public Wild(Properties p) {
            super(p);
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return CODEC;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE;
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return super.mayPlaceOn(state, level, pos) || state.is(BlockTags.SAND);
        }
    }
}
