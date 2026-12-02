package ch.rere232.tobacco.recipe;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModRecipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * Manual workstation recipe (rolling table, cigar table, pipe workshop, electronics bench, bar counter).
 * Shapeless with counts; {@code tools} must be present but are not consumed (damageable tools lose 1 durability).
 * When {@code copy_components} is set, the result inherits quality / variety / genetics of the first matching input.
 */
public record StationRecipe(String station, List<SizedIngredient> inputs, List<Ingredient> tools, ItemStack result,
                            boolean acceptsFilter, boolean copyComponents) implements Recipe<StationRecipe.Input> {

    public static final int SLOTS = 6;

    public record Input(List<ItemStack> items) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index < items.size() ? items.get(index) : ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return items.size();
        }
    }

    /** Slot usage computed by {@link #allocate}: amount consumed per slot, tool slots and filter slot. */
    public record Allocation(int[] consume, boolean[] tool, int filterSlot, int firstInputSlot) {}

    @Nullable
    public Allocation allocate(Input input) {
        int n = input.size();
        int[] left = new int[n];
        int[] consume = new int[n];
        boolean[] tool = new boolean[n];
        for (int i = 0; i < n; i++) left[i] = input.getItem(i).getCount();

        for (Ingredient t : tools) {
            boolean found = false;
            for (int i = 0; i < n && !found; i++) {
                if (!tool[i] && left[i] > 0 && consume[i] == 0 && t.test(input.getItem(i))) {
                    tool[i] = true;
                    found = true;
                }
            }
            if (!found) return null;
        }

        int first = -1;
        for (SizedIngredient s : inputs) {
            int need = s.count();
            for (int i = 0; i < n && need > 0; i++) {
                if (tool[i] || left[i] <= 0 || !s.ingredient().test(input.getItem(i))) continue;
                int take = Math.min(need, left[i]);
                left[i] -= take;
                consume[i] += take;
                need -= take;
                if (first < 0) first = i;
            }
            if (need > 0) return null;
        }

        int filter = -1;
        for (int i = 0; i < n; i++) {
            ItemStack s = input.getItem(i);
            if (s.isEmpty() || tool[i] || consume[i] > 0) continue;
            if (acceptsFilter && filter < 0 && s.is(ModItems.FILTER.get())) {
                filter = i;
                continue;
            }
            return null; // unexpected item
        }
        return new Allocation(consume, tool, filter, first);
    }

    @Override
    public boolean matches(Input input, Level level) {
        return allocate(input) != null;
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        Allocation a = allocate(input);
        ItemStack out = result.copy();
        if (a == null) return out;
        if (copyComponents && a.firstInputSlot() >= 0) {
            ComponentCopy.copyCraftingComponents(input.getItem(a.firstInputSlot()), out);
        }
        if (a.filterSlot() >= 0) out.set(ch.rere232.tobacco.registry.ModDataComponents.FILTERED.get(), true);
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        inputs.forEach(s -> list.add(s.ingredient()));
        list.addAll(tools);
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STATION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.STATION.get();
    }

    public static class Serializer implements RecipeSerializer<StationRecipe> {
        private static final MapCodec<StationRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.fieldOf("station").forGetter(StationRecipe::station),
                SizedIngredient.FLAT_CODEC.listOf().fieldOf("inputs").forGetter(StationRecipe::inputs),
                Ingredient.CODEC_NONEMPTY.listOf().optionalFieldOf("tools", List.of()).forGetter(StationRecipe::tools),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(StationRecipe::result),
                Codec.BOOL.optionalFieldOf("accepts_filter", false).forGetter(StationRecipe::acceptsFilter),
                Codec.BOOL.optionalFieldOf("copy_components", true).forGetter(StationRecipe::copyComponents)
        ).apply(i, StationRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, StationRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, StationRecipe::station,
                SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), StationRecipe::inputs,
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), StationRecipe::tools,
                ItemStack.STREAM_CODEC, StationRecipe::result,
                ByteBufCodecs.BOOL, StationRecipe::acceptsFilter,
                ByteBufCodecs.BOOL, StationRecipe::copyComponents,
                StationRecipe::new);

        @Override
        public MapCodec<StationRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StationRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }

    /** Recipes asking for a specific variety / quality beat generic ones. */
    static int specificity(List<SizedIngredient> inputs) {
        int score = 0;
        for (SizedIngredient s : inputs) score += s.ingredient().isCustom() ? 100 : 10;
        return score;
    }

    /** Finds the station recipe for these slots (the most specific one when several match). */
    public static java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<StationRecipe>> find(Level level, String station, List<ItemStack> items) {
        Input in = new Input(new ArrayList<>(items));
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.STATION.get()).stream()
                .filter(h -> h.value().station().equals(station) && h.value().matches(in, level))
                .max(java.util.Comparator.comparingInt(h -> specificity(h.value().inputs())));
    }
}
