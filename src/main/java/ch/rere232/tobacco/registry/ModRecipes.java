package ch.rere232.tobacco.registry;

import java.util.function.Supplier;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.recipe.ProcessingRecipe;
import ch.rere232.tobacco.recipe.StationRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    private ModRecipes() {}

    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, TobaccoMod.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, TobaccoMod.MODID);

    public static final Supplier<RecipeType<StationRecipe>> STATION = TYPES.register("station",
            () -> RecipeType.simple(TobaccoMod.id("station")));
    public static final Supplier<RecipeSerializer<StationRecipe>> STATION_SERIALIZER = SERIALIZERS.register("station",
            StationRecipe.Serializer::new);

    public static final Supplier<RecipeType<ProcessingRecipe>> PROCESSING = TYPES.register("processing",
            () -> RecipeType.simple(TobaccoMod.id("processing")));
    public static final Supplier<RecipeSerializer<ProcessingRecipe>> PROCESSING_SERIALIZER = SERIALIZERS.register("processing",
            ProcessingRecipe.Serializer::new);
}
