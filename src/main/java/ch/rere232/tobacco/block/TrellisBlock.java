package ch.rere232.tobacco.block;

import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Trellis (wood + string). Hops and vines are planted on a trellis standing on soil and climb one trellis up
 * (2 blocks). Hops are cut with shears and regrow; grapes are picked by hand.
 */
public class TrellisBlock extends Block {
    public enum Plant implements StringRepresentable {
        NONE, HOPS, RED_GRAPE, WHITE_GRAPE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Plant> PLANT = EnumProperty.create("plant", Plant.class);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final VoxelShape SHAPE = Block.box(1, 0, 6, 15, 16, 10);

    public TrellisBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(PLANT, Plant.NONE).setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(PLANT, AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(PLANT) == Plant.NONE ? SHAPE : Shapes.empty();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(PLANT) != Plant.NONE;
    }

    private static Plant plantFor(ItemStack stack) {
        if (stack.is(ModItems.HOPS_RHIZOME.get())) return Plant.HOPS;
        if (stack.is(ModItems.RED_GRAPES.get())) return Plant.RED_GRAPE;
        if (stack.is(ModItems.WHITE_GRAPES.get())) return Plant.WHITE_GRAPE;
        return Plant.NONE;
    }

    private static boolean onSoil(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(BlockTags.DIRT) || below.is(net.minecraft.world.level.block.Blocks.FARMLAND);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) < 9) return;
        int age = state.getValue(AGE);
        // vines love sun: faster with open sky
        int chance = level.canSeeSky(pos) ? 4 : 7;
        if (age < 3 && random.nextInt(chance) == 0) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
        } else if (age == 3 && onSoil(level, pos)) {
            BlockPos up = pos.above();
            BlockState upState = level.getBlockState(up);
            if (upState.getBlock() == this && upState.getValue(PLANT) == Plant.NONE) {
                level.setBlock(up, upState.setValue(PLANT, state.getValue(PLANT)).setValue(AGE, 0), 2);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        Plant plant = state.getValue(PLANT);
        if (plant == Plant.NONE) {
            Plant p = plantFor(stack);
            if (p != Plant.NONE && onSoil(level, pos)) {
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(PLANT, p).setValue(AGE, 0), 3);
                    stack.consume(1, player);
                    level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1f, 1f);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (plant == Plant.HOPS && stack.is(Items.SHEARS) && state.getValue(AGE) == 3) {
            if (!level.isClientSide) {
                popResource(level, pos, new ItemStack(ModItems.HOPS.get(), 1 + level.random.nextInt(3)));
                level.setBlock(pos, state.setValue(AGE, 1), 3);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1f, 1f);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Plant plant = state.getValue(PLANT);
        if ((plant == Plant.RED_GRAPE || plant == Plant.WHITE_GRAPE) && state.getValue(AGE) == 3) {
            if (!level.isClientSide) {
                Item grapes = plant == Plant.RED_GRAPE ? ModItems.RED_GRAPES.get() : ModItems.WHITE_GRAPES.get();
                popResource(level, pos, new ItemStack(grapes, 2 + level.random.nextInt(3)));
                level.setBlock(pos, state.setValue(AGE, 1), 3);
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1f, 1f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
