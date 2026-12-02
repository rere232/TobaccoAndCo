package ch.rere232.tobacco.block;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTriggers;
import ch.rere232.tobacco.world.PlayerStats;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/** Simple functional blocks: hookah, ashtray, keg, liquid tank, sign, counter, broken machine. */
public final class Furniture {
    private Furniture() {}

    /** Horizontal block with a custom shape (counter, sign, decorative). */
    public static class Facing extends HorizontalDirectionalBlock {
        private final VoxelShape shape;

        public Facing(Properties p, VoxelShape shape) {
            super(p);
            this.shape = shape;
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return shape;
        }
    }

    /** Base for small block-entity blocks. */
    abstract static class EntityFurniture extends BaseEntityBlock {
        private final VoxelShape shape;

        EntityFurniture(Properties p, VoxelShape shape) {
            super(p);
            this.shape = shape;
        }

        @Override
        protected MapCodec<? extends BaseEntityBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return shape;
        }
    }

    public static class Hookah extends EntityFurniture {
        public Hookah(Properties p) {
            super(p, Block.box(4, 0, 4, 12, 16, 12));
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new HookahBlockEntity(pos, state);
        }

        @Nullable
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return createTickerHelper(type, ModBlockEntities.HOOKAH.get(), HookahBlockEntity::tick);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (level.getBlockEntity(pos) instanceof HookahBlockEntity h && h.interact(player, stack)) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (level.getBlockEntity(pos) instanceof HookahBlockEntity h && h.interact(player, ItemStack.EMPTY)) {
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }

        @Override
        protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
            if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof HookahBlockEntity h && !h.bowl().isEmpty()) {
                popResource(level, pos, h.bowl());
            }
            super.onRemove(state, level, pos, newState, moved);
        }
    }

    public static class Ashtray extends EntityFurniture {
        public Ashtray(Properties p) {
            super(p, Block.box(4, 0, 4, 12, 3, 12));
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new SmallBlockEntities.Ashtray(pos, state);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!(stack.is(ModItems.CIGARETTE_BUTT.get()) || stack.is(ModItems.ASH.get()))) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (level.getBlockEntity(pos) instanceof SmallBlockEntities.Ashtray a && !level.isClientSide) {
                int n = a.add(stack.getCount());
                stack.shrink(n);
                if (n > 0 && player instanceof ServerPlayer sp) recordUse(sp);
                level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.5f, 1.4f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        public static void recordUse(ServerPlayer sp) {
            PlayerStats stats = sp.getData(ch.rere232.tobacco.registry.ModAttachments.STATS);
            if (stats.addAshtrayUse() >= 100) ModTriggers.fire(sp, "good_citizen");
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (level.getBlockEntity(pos) instanceof SmallBlockEntities.Ashtray a && a.contents() > 0) {
                if (!level.isClientSide) {
                    int n = a.takeAll();
                    popResource(level, pos.above(), new ItemStack(ModItems.ASH.get(), Math.max(1, n / 2)));
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }
    }

    public static class Keg extends EntityFurniture {
        public Keg(Properties p) {
            super(p, Block.box(2, 0, 2, 14, 14, 14));
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new KegBlockEntity(pos, state);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (level.getBlockEntity(pos) instanceof KegBlockEntity k && k.interact(player, stack)) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
    }

    public static class Tank extends EntityFurniture {
        public Tank(Properties p) {
            super(p, Block.box(1, 0, 1, 15, 16, 15));
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new SmallBlockEntities.Tank(pos, state);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof SmallBlockEntities.Tank t) {
                var fluid = t.tank().getFluid();
                player.displayClientMessage(fluid.isEmpty() ? Component.translatable("message.tobacco.tank.empty")
                        : Component.translatable("message.tobacco.tank", fluid.getHoverName(), fluid.getAmount(), SmallBlockEntities.Tank.CAPACITY), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        protected boolean hasAnalogOutputSignal(BlockState state) {
            return true;
        }

        @Override
        protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
            return level.getBlockEntity(pos) instanceof SmallBlockEntities.Tank t
                    ? Math.round(15f * t.tank().getFluidAmount() / SmallBlockEntities.Tank.CAPACITY) : 0;
        }
    }

    /** Ruined-factory machine: repair it with 4 iron ingots and a redstone dust to get a working machine. */
    public static class Broken extends Facing {
        public static final IntegerProperty REPAIR = IntegerProperty.create("repair", 0, 4);
        private final Supplier<? extends Block> repaired;

        public Broken(Properties p, Supplier<? extends Block> repaired) {
            super(p, net.minecraft.world.phys.shapes.Shapes.block());
            this.repaired = repaired;
            registerDefaultState(defaultBlockState().setValue(REPAIR, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(FACING, REPAIR);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            int r = state.getValue(REPAIR);
            boolean ok = (r < 4 && stack.is(Items.IRON_INGOT)) || (r == 4 && stack.is(Items.REDSTONE));
            if (!ok) {
                if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.tobacco.broken", 4 - r), true);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                stack.consume(1, player);
                if (r < 4) {
                    level.setBlock(pos, state.setValue(REPAIR, r + 1), 3);
                    level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.2f);
                } else {
                    BlockState fixed = repaired.get().defaultBlockState();
                    if (fixed.hasProperty(FACING)) fixed = fixed.setValue(FACING, state.getValue(FACING));
                    level.setBlock(pos, fixed, 3);
                    level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1f, 1f);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
