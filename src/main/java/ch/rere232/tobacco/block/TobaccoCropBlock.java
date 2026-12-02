package ch.rere232.tobacco.block;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * Tobacco plant of one {@link Variety}, 8 growth stages (age 0-7), section 3.
 * <ul>
 *   <li>light >= 9 (except Nether / End varieties); cold biomes halve growth, snow can kill exposed plants</li>
 *   <li>Oriental grows without water; Criollo is 1.5x slower; Crimson only grows in the Nether on crimson nylium;
 *       Chorus grows on end stone next to chorus plants</li>
 *   <li>topping with shears at stage 6+ (age 5): +1 leaf and +1 quality</li>
 *   <li>the block entity keeps the seed grades; see {@code TobaccoHarvestFunction}</li>
 * </ul>
 */
public class TobaccoCropBlock extends CropBlock implements EntityBlock {
    public static final BooleanProperty TOPPED = BooleanProperty.create("topped");
    public static final int TOPPING_AGE = 5;

    private final Variety variety;
    private final Supplier<? extends Item> seeds;

    public TobaccoCropBlock(Properties properties, Variety variety, Supplier<? extends Item> seeds) {
        super(properties);
        this.variety = variety;
        this.seeds = seeds;
        registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(TOPPED, false));
    }

    public Variety variety() {
        return variety;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.AGE_7, TOPPED);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seeds.get();
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return switch (variety) {
            case CRIMSON -> state.is(Blocks.CRIMSON_NYLIUM);
            case CHORUS -> state.is(Blocks.END_STONE);
            default -> super.mayPlaceOn(state, level, pos);
        };
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (variety == Variety.CRIMSON || variety == Variety.CHORUS) {
            return mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
        }
        return super.canSurvive(state, level, pos);
    }

    private boolean nearChorus(Level level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 3, 4))) {
            BlockState s = level.getBlockState(p);
            if (s.is(Blocks.CHORUS_PLANT) || s.is(Blocks.CHORUS_FLOWER)) return true;
        }
        return false;
    }

    private boolean environmentAllows(ServerLevel level, BlockPos pos) {
        return switch (variety) {
            case CRIMSON -> level.dimension() == Level.NETHER;
            case CHORUS -> nearChorus(level, pos);
            default -> level.getRawBrightness(pos, 0) >= 9;
        };
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) return;
        boolean cold = !variety.coldResistant && level.getBiome(pos).value().coldEnoughToSnow(pos);
        if (cold && level.isRaining() && level.canSeeSky(pos) && random.nextInt(8) == 0) {
            level.destroyBlock(pos, false);
            Block.popResource(level, pos, new ItemStack(getBaseSeedId()));
            return;
        }
        int age = getAge(state);
        if (age >= getMaxAge() || !environmentAllows(level, pos)) return;
        if (cold && random.nextBoolean()) return;

        float speed = getGrowthSpeed(state, level, pos);
        if (!variety.needsWater) speed = Math.max(speed, 5f);
        if (variety == Variety.CRIMSON || variety == Variety.CHORUS) speed = 5f;
        speed /= variety.growthMultiplier;
        boolean roll = random.nextInt((int) (25.0F / speed) + 1) == 0;
        if (CommonHooks.canCropGrow(level, pos, state, roll)) {
            level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(getMaxAge(), getAge(state) + getBonemealAgeIncrease(level));
        level.setBlock(pos, state.setValue(AGE, age), Block.UPDATE_CLIENTS);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.SHEARS) && !state.getValue(TOPPED) && getAge(state) >= TOPPING_AGE) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(TOPPED, true), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0f, 1.2f);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof TobaccoCropBlockEntity be) {
            be.setGenetics(stack.getOrDefault(ModDataComponents.GENETICS.get(), Genetics.DEFAULT));
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TobaccoCropBlockEntity(pos, state);
    }
}
