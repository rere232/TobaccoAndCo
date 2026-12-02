package ch.rere232.tobacco.registry;

import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    private ModTags() {}

    private static TagKey<Item> item(String id) {
        return TagKey.create(Registries.ITEM, TobaccoMod.id(id));
    }

    public static final TagKey<Item> PRODUCTS = item("products");
    public static final TagKey<Item> CIGARETTES = item("cigarettes");
    public static final TagKey<Item> CIGARS = item("cigars");
    public static final TagKey<Item> SNUFFS = item("snuffs");
    public static final TagKey<Item> POUCHES = item("pouches");
    public static final TagKey<Item> PIPE_TOBACCO = item("pipe_tobacco");
    public static final TagKey<Item> MOLASSES = item("molasses");
    public static final TagKey<Item> CIGARETTE_PACKS = item("cigarette_packs");
    public static final TagKey<Item> DRINKS = item("drinks");
    public static final TagKey<Item> AGEABLE_DRINKS = item("ageable_drinks");
    public static final TagKey<Item> WINES = item("wines");
    public static final TagKey<Item> COCKTAILS = item("cocktails");
    public static final TagKey<Item> CIGARETTE_HOLDERS = item("cigarette_holders");
}
