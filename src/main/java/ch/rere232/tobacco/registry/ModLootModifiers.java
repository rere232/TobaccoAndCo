package ch.rere232.tobacco.registry;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.loot.AddItemModifier;
import ch.rere232.tobacco.loot.TobaccoHarvestFunction;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    private ModLootModifiers() {}

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, TobaccoMod.MODID);
    public static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, TobaccoMod.MODID);

    public static final Supplier<MapCodec<AddItemModifier>> ADD_ITEM = SERIALIZERS.register("add_item", () -> AddItemModifier.CODEC);
    public static final Supplier<MapCodec<ch.rere232.tobacco.loot.PiglinCigarModifier>> PIGLIN_CIGAR = SERIALIZERS.register("piglin_cigar",
            () -> ch.rere232.tobacco.loot.PiglinCigarModifier.CODEC);

    public static final Supplier<LootItemFunctionType<TobaccoHarvestFunction>> TOBACCO_HARVEST = FUNCTIONS.register("tobacco_harvest",
            () -> new LootItemFunctionType<>(TobaccoHarvestFunction.CODEC));
}
