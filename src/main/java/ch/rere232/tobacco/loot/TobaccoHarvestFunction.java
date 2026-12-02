package ch.rere232.tobacco.loot;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ch.rere232.tobacco.block.TobaccoCropBlock;
import ch.rere232.tobacco.block.TobaccoCropBlockEntity;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.recipe.ComponentCopy;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModLootModifiers;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

/**
 * Applies variety, grades, quality and hybridisation to tobacco harvests (section 3).
 * {@code mode: "leaf"}: variety + genetics on leaves, extra leaves from yield grade and topping,
 * quality = C + variety bonus + topping + (aroma 5: 50% chance of +1).
 * {@code mode: "seed"}: seeds inherit mutated grades; 5% chance of a hybrid if a different variety grows next to it.
 */
public class TobaccoHarvestFunction extends LootItemConditionalFunction {
    public static final MapCodec<TobaccoHarvestFunction> CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i)
            .and(Codec.STRING.fieldOf("mode").forGetter(f -> f.mode))
            .apply(i, TobaccoHarvestFunction::new));

    private final String mode;

    protected TobaccoHarvestFunction(List<LootItemCondition> conditions, String mode) {
        super(conditions);
        this.mode = mode;
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext ctx) {
        BlockState state = ctx.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state == null || !(state.getBlock() instanceof TobaccoCropBlock crop)) return stack;
        BlockEntity be = ctx.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        Genetics g = be instanceof TobaccoCropBlockEntity t ? t.genetics() : Genetics.DEFAULT;
        boolean topped = state.getValue(TobaccoCropBlock.TOPPED);

        if (mode.equals("leaf")) {
            stack.set(ModDataComponents.VARIETY.get(), crop.variety());
            stack.set(ModDataComponents.GENETICS.get(), new Genetics(g.yield(), g.nicotine(), g.aroma(), false));
            stack.grow(g.extraLeaves() + (topped ? 1 : 0));
            int bonus = crop.variety().qualityBonus + (topped ? 1 : 0)
                    + (g.aroma() >= 5 && ctx.getRandom().nextBoolean() ? 1 : 0);
            ComponentCopy.setQuality(stack, Quality.C);
            ComponentCopy.raiseQuality(stack, bonus);
            return stack;
        }

        // seeds
        Genetics child = g.mutate(ctx.getRandom());
        Vec3 origin = ctx.getParamOrNull(LootContextParams.ORIGIN);
        if (origin != null && ctx.getRandom().nextFloat() < 0.05f) {
            BlockPos pos = BlockPos.containing(origin);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = pos.relative(d);
                BlockState ns = ctx.getLevel().getBlockState(n);
                if (ns.getBlock() instanceof TobaccoCropBlock other && other.variety() != crop.variety()) {
                    Genetics og = ctx.getLevel().getBlockEntity(n) instanceof TobaccoCropBlockEntity ot ? ot.genetics() : Genetics.DEFAULT;
                    child = g.crossWith(og, ctx.getRandom());
                    if (stack.isEmpty() || stack.getCount() == 0) stack.setCount(1);
                    Entity e = ctx.getParamOrNull(LootContextParams.THIS_ENTITY);
                    if (e instanceof ServerPlayer sp) ModTriggers.fire(sp, "hybrid");
                    break;
                }
            }
        }
        if (!child.equals(Genetics.DEFAULT)) stack.set(ModDataComponents.GENETICS.get(), child);
        return stack;
    }

    @Override
    public LootItemFunctionType<TobaccoHarvestFunction> getType() {
        return ModLootModifiers.TOBACCO_HARVEST.get();
    }
}
