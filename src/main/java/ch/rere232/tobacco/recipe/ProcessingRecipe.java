package ch.rere232.tobacco.recipe;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModRecipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * Timed machine recipe used by every processing machine (section 4 and 14).
 *
 * @param machines         machine ids accepting the recipe (e.g. screw_press and hydraulic_press)
 * @param water            water consumed in mB (0 = none)
 * @param time             ticks for timed machines, clicks for manual ones
 * @param copyComponents   outputs inherit quality / variety / genetics / target from the first input
 * @param qualityBonus     quality steps added to the first output
 * @param resultFromTarget the first output's item is replaced by the {@code tobacco:target} of the first input
 */
public record ProcessingRecipe(List<String> machines, List<SizedIngredient> inputs, int water, List<Output> outputs,
                               int time, boolean copyComponents, int qualityBonus, boolean resultFromTarget)
        implements Recipe<ProcessingRecipe.Input> {

    public record Output(ItemStack stack, float chance) {
        public static final Codec<Output> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.STRICT_CODEC.fieldOf("item").forGetter(Output::stack),
                Codec.floatRange(0, 1).optionalFieldOf("chance", 1f).forGetter(Output::chance)
        ).apply(i, Output::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Output> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Output::stack, ByteBufCodecs.FLOAT, Output::chance, Output::new);
    }

    public record Input(String machine, List<ItemStack> items, int water) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return items.get(index);
        }

        @Override
        public int size() {
            return items.size();
        }
    }

    /** For each ingredient, the input slot it consumes from; null if no match. */
    @Nullable
    public int[] allocate(Input input) {
        if (!machines.contains(input.machine()) || input.water() < water) return null;
        int[] slots = new int[inputs.size()];
        boolean[] used = new boolean[input.size()];
        for (int k = 0; k < inputs.size(); k++) {
            SizedIngredient s = inputs.get(k);
            slots[k] = -1;
            for (int i = 0; i < input.size(); i++) {
                ItemStack st = input.getItem(i);
                if (!used[i] && st.getCount() >= s.count() && s.ingredient().test(st)) {
                    used[i] = true;
                    slots[k] = i;
                    break;
                }
            }
            if (slots[k] < 0) return null;
        }
        return slots;
    }

    @Override
    public boolean matches(Input input, Level level) {
        return allocate(input) != null;
    }

    /** Rolls outputs (with chances) for one craft. */
    public List<ItemStack> roll(Input input, RandomSource random) {
        int[] slots = allocate(input);
        ItemStack first = slots == null || slots.length == 0 ? ItemStack.EMPTY : input.getItem(slots[0]);
        NonNullList<ItemStack> out = NonNullList.create();
        for (int k = 0; k < outputs.size(); k++) {
            Output o = outputs.get(k);
            if (o.chance() < 1f && random.nextFloat() >= o.chance()) continue;
            ItemStack stack = o.stack().copy();
            if (k == 0 && resultFromTarget) {
                ResourceLocation target = first.get(ModDataComponents.TARGET.get());
                Item item = target == null ? null : BuiltInRegistries.ITEM.getOptional(target).orElse(null);
                if (item == null) continue;
                stack = new ItemStack(item, stack.getCount());
                ComponentCopy.copyCraftingComponents(first, stack);
            } else if (k == 0 && copyComponents) {
                ComponentCopy.copyAll(first, stack);
            }
            if (k == 0 && qualityBonus > 0) ComponentCopy.raiseQuality(stack, qualityBonus);
            out.add(stack);
        }
        return out;
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst().stack().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst().stack();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        inputs.forEach(s -> list.add(s.ingredient()));
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PROCESSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.PROCESSING.get();
    }

    /** The most specific matching recipe wins (most ingredients, then most items, then water). */
    public static Optional<RecipeHolder<ProcessingRecipe>> find(Level level, Input input) {
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.PROCESSING.get()).stream()
                .filter(h -> h.value().matches(input, level))
                .max(java.util.Comparator.<RecipeHolder<ProcessingRecipe>>comparingInt(h -> StationRecipe.specificity(h.value().inputs()))
                        .thenComparingInt(h -> h.value().inputs().stream().mapToInt(SizedIngredient::count).sum())
                        .thenComparingInt(h -> h.value().water()));
    }

    public static class Serializer implements RecipeSerializer<ProcessingRecipe> {
        private static final Codec<List<String>> MACHINES = Codec.either(Codec.STRING, Codec.STRING.listOf())
                .xmap(e -> e.map(List::of, l -> l), l -> l.size() == 1 ? com.mojang.datafixers.util.Either.left(l.getFirst())
                        : com.mojang.datafixers.util.Either.right(l));

        private static final MapCodec<ProcessingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                MACHINES.fieldOf("machine").forGetter(ProcessingRecipe::machines),
                SizedIngredient.FLAT_CODEC.listOf().fieldOf("inputs").forGetter(ProcessingRecipe::inputs),
                Codec.intRange(0, 100_000).optionalFieldOf("water", 0).forGetter(ProcessingRecipe::water),
                Output.CODEC.listOf().fieldOf("outputs").forGetter(ProcessingRecipe::outputs),
                Codec.intRange(1, 10_000_000).fieldOf("time").forGetter(ProcessingRecipe::time),
                Codec.BOOL.optionalFieldOf("copy_components", false).forGetter(ProcessingRecipe::copyComponents),
                Codec.intRange(0, 3).optionalFieldOf("quality_bonus", 0).forGetter(ProcessingRecipe::qualityBonus),
                Codec.BOOL.optionalFieldOf("result_from_target", false).forGetter(ProcessingRecipe::resultFromTarget)
        ).apply(i, ProcessingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, ProcessingRecipe> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public ProcessingRecipe decode(RegistryFriendlyByteBuf buf) {
                return new ProcessingRecipe(
                        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).decode(buf),
                        SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                        buf.readVarInt(),
                        Output.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                        buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readBoolean());
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ProcessingRecipe r) {
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).encode(buf, r.machines());
                SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, r.inputs());
                buf.writeVarInt(r.water());
                Output.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, r.outputs());
                buf.writeVarInt(r.time());
                buf.writeBoolean(r.copyComponents());
                buf.writeVarInt(r.qualityBonus());
                buf.writeBoolean(r.resultFromTarget());
            }
        };

        @Override
        public MapCodec<ProcessingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ProcessingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
