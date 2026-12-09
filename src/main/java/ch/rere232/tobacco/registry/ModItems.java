package ch.rere232.tobacco.registry;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.item.CaseItem;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.LighterItem;
import ch.rere232.tobacco.item.PipeItem;
import ch.rere232.tobacco.item.ProductItem;
import ch.rere232.tobacco.item.ProductItem.Kind;
import ch.rere232.tobacco.item.SimpleItems;
import ch.rere232.tobacco.item.VapeItem;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TobaccoMod.MODID);

    private static Item.Properties p() {
        return new Item.Properties();
    }

    private static DeferredItem<Item> simple(String id) {
        return ITEMS.registerSimpleItem(id);
    }

    private static DeferredItem<SimpleItems.Material> material(String id, boolean quality) {
        return ITEMS.register(id, () -> new SimpleItems.Material(p(), quality));
    }

    // ================================================================== tobacco: agriculture

    public static final Map<Variety, DeferredItem<SimpleItems.Seed>> SEEDS = new EnumMap<>(Variety.class);

    static {
        for (Variety v : Variety.values()) {
            SEEDS.put(v, ITEMS.register(v.getSerializedName() + "_seeds",
                    () -> new SimpleItems.Seed(ModBlocks.TOBACCO.get(v).get(), p())));
        }
    }

    public static final DeferredItem<SimpleItems.Material> GREEN_TOBACCO_LEAF = material("green_tobacco_leaf", true);
    public static final DeferredItem<SimpleItems.Material> DRIED_TOBACCO_LEAF = material("dried_tobacco_leaf", true);
    public static final DeferredItem<SimpleItems.Material> FERMENTED_TOBACCO_LEAF = material("fermented_tobacco_leaf", true);
    public static final DeferredItem<SimpleItems.Material> CHOPPED_TOBACCO = material("chopped_tobacco", true);
    public static final DeferredItem<SimpleItems.Material> TOBACCO_POWDER = material("tobacco_powder", true);
    public static final DeferredItem<Item> MOLDY_TOBACCO_LEAF = simple("moldy_tobacco_leaf");
    public static final DeferredItem<Item> TOBACCO_STALK = simple("tobacco_stalk");
    public static final DeferredItem<SimpleItems.Ash> ASH = ITEMS.register("ash", () -> new SimpleItems.Ash(p()));
    public static final DeferredItem<SimpleItems.Butt> CIGARETTE_BUTT = ITEMS.register("cigarette_butt", () -> new SimpleItems.Butt(p()));
    public static final DeferredItem<ItemNameBlockItem> MINT = ITEMS.register("mint", () -> new ItemNameBlockItem(ModBlocks.MINT.get(), p()));
    public static final DeferredItem<Item> SALT = simple("salt");
    public static final DeferredItem<Item> HOOKAH_CHARCOAL = simple("hookah_charcoal");
    public static final DeferredItem<Item> GLYCERIN = simple("glycerin");
    public static final DeferredItem<Item> CELLULOSE = simple("cellulose");
    public static final DeferredItem<Item> NICOTINE_VIAL = simple("nicotine_vial");
    public static final DeferredItem<Item> E_LIQUID = simple("e_liquid");
    public static final DeferredItem<Item> MOLASSES = simple("molasses");
    /** Recipe ingredients kept after crafting (crafting remainder = itself). */
    public static final DeferredItem<Item> MANUFACTURING_PLANS = ITEMS.register("manufacturing_plans",
            () -> new Item(p().stacksTo(1).rarity(Rarity.UNCOMMON)) {
                @Override
                public net.minecraft.world.item.ItemStack getCraftingRemainingItem(net.minecraft.world.item.ItemStack stack) {
                    return stack.copyWithCount(1);
                }

                @Override
                public boolean hasCraftingRemainingItem(net.minecraft.world.item.ItemStack stack) {
                    return true;
                }
            });
    public static final DeferredItem<Item> CIGAR_MOLD = ITEMS.register("cigar_mold", () -> new Item(p().durability(64)));
    public static final DeferredItem<Item> SPEED_MODULE = ITEMS.register("speed_module", () -> new Item(p().stacksTo(1)));
    public static final DeferredItem<Item> EFFICIENCY_MODULE = ITEMS.register("efficiency_module", () -> new Item(p().stacksTo(1)));

    // ================================================================== tobacco: products (section 2)

    public static final DeferredItem<ProductItem> ROLLED_CIGARETTE = ITEMS.register("rolled_cigarette", () -> ProductItem.cigarette(p()));
    public static final DeferredItem<ProductItem> BIDI = ITEMS.register("bidi", () -> ProductItem.cigarette(p()));
    public static final DeferredItem<ProductItem> UNFILTERED_CIGARETTE = ITEMS.register("unfiltered_cigarette", () -> ProductItem.cigarette(p()));
    public static final DeferredItem<ProductItem> FACTORY_CIGARETTE = ITEMS.register("factory_cigarette", () -> ProductItem.cigarette(p()));
    public static final DeferredItem<ProductItem> MENTHOL_CIGARETTE = ITEMS.register("menthol_cigarette", () -> ProductItem.cigarette(p()));
    public static final DeferredItem<ProductItem> SLIM_CIGARETTE = ITEMS.register("slim_cigarette", () -> ProductItem.cigarette(p()));
    public static final DeferredItem<ProductItem> CRIMSON_CIGARETTE = ITEMS.register("crimson_cigarette", () -> ProductItem.cigarette(p().fireResistant()));
    public static final DeferredItem<ProductItem> CIGARILLO = ITEMS.register("cigarillo", () -> ProductItem.cigar(p(), 1, true));
    public static final DeferredItem<ProductItem> CLASSIC_CIGAR = ITEMS.register("classic_cigar", () -> ProductItem.cigar(p(), 2, false));
    /** Not yet aged: becomes a luxury cigar after 3 days in a humidor. */
    public static final DeferredItem<SimpleItems.Material> UNAGED_CIGAR = ITEMS.register("unaged_cigar", () -> new SimpleItems.Material(p().stacksTo(8), true));
    public static final DeferredItem<ProductItem> LUXURY_CIGAR = ITEMS.register("luxury_cigar", () -> ProductItem.cigar(p().rarity(Rarity.UNCOMMON), 3, false));
    public static final DeferredItem<ProductItem> VINTAGE_CIGAR = ITEMS.register("vintage_cigar", () -> ProductItem.cigar(p().rarity(Rarity.RARE), 3, false));
    public static final DeferredItem<ProductItem> CHORUS_CIGAR = ITEMS.register("chorus_cigar", () -> ProductItem.cigar(p().rarity(Rarity.UNCOMMON), 2, false));
    public static final DeferredItem<SimpleItems.GoldBandedCigar> GOLD_BANDED_CIGAR = ITEMS.register("gold_banded_cigar", () -> new SimpleItems.GoldBandedCigar(p()));

    public static final DeferredItem<PipeItem> BAMBOO_PIPE = ITEMS.register("bamboo_pipe", () -> new PipeItem(p().durability(64)));
    public static final DeferredItem<PipeItem> WOODEN_PIPE = ITEMS.register("wooden_pipe", () -> new PipeItem(p().durability(200)));
    public static final DeferredItem<PipeItem> MEERSCHAUM_PIPE = ITEMS.register("meerschaum_pipe", () -> new PipeItem(p().durability(500).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<SimpleItems.Material> HONEY_PIPE_TOBACCO = material("honey_pipe_tobacco", true);
    public static final DeferredItem<SimpleItems.Material> BERRY_PIPE_TOBACCO = material("berry_pipe_tobacco", true);
    public static final DeferredItem<SimpleItems.Material> COCOA_PIPE_TOBACCO = material("cocoa_pipe_tobacco", true);
    public static final DeferredItem<SimpleItems.Material> APPLE_PIPE_TOBACCO = material("apple_pipe_tobacco", true);

    public static final DeferredItem<Item> APPLE_MOLASSES = simple("apple_molasses");
    public static final DeferredItem<Item> MINT_MOLASSES = simple("mint_molasses");
    public static final DeferredItem<Item> WATERMELON_MOLASSES = simple("watermelon_molasses");
    public static final DeferredItem<Item> GLOW_BERRY_MOLASSES = simple("glow_berry_molasses");
    public static final DeferredItem<Item> CHORUS_MOLASSES = simple("chorus_molasses");

    private static DeferredItem<ProductItem> smokeless(String id, Kind kind, int ticks) {
        return ITEMS.register(id, () -> new ProductItem(p(), kind, ticks, false, 1, false));
    }

    public static final DeferredItem<ProductItem> LOOSE_SNUS = smokeless("loose_snus", Kind.SNUS, 24);
    public static final DeferredItem<ProductItem> PORTION_SNUS = smokeless("portion_snus", Kind.SNUS, 20);
    public static final DeferredItem<ProductItem> NICOPOD_4MG = smokeless("nicopod_4mg", Kind.POUCH, 20);
    public static final DeferredItem<ProductItem> NICOPOD_8MG = smokeless("nicopod_8mg", Kind.POUCH, 20);
    public static final DeferredItem<ProductItem> NICOPOD_16MG = smokeless("nicopod_16mg", Kind.POUCH, 20);
    public static final DeferredItem<ProductItem> SNUFF = smokeless("snuff", Kind.SNUFF, 16);
    public static final DeferredItem<ProductItem> MENTHOL_SNUFF = smokeless("menthol_snuff", Kind.SNUFF, 16);
    public static final DeferredItem<ProductItem> CHEWING_TOBACCO = smokeless("chewing_tobacco", Kind.CHEW, 32);
    public static final DeferredItem<ProductItem> NICOTINE_PATCH = smokeless("nicotine_patch", Kind.PATCH, 10);
    public static final DeferredItem<ProductItem> NICOTINE_GUM = smokeless("nicotine_gum", Kind.GUM, 32);
    public static final DeferredItem<VapeItem> E_CIGARETTE = ITEMS.register("e_cigarette", () -> new VapeItem(p(), true, 50));
    public static final DeferredItem<VapeItem> DISPOSABLE_PUFF = ITEMS.register("disposable_puff", () -> new VapeItem(p(), false, 30));
    public static final DeferredItem<Item> EMPTY_PUFF = simple("empty_puff");

    public static final DeferredItem<SimpleItems.Pack> CIGARETTE_PACK = ITEMS.register("cigarette_pack", () -> new SimpleItems.Pack(p(), FACTORY_CIGARETTE));
    public static final DeferredItem<SimpleItems.Pack> MENTHOL_CIGARETTE_PACK = ITEMS.register("menthol_cigarette_pack", () -> new SimpleItems.Pack(p(), MENTHOL_CIGARETTE));
    public static final DeferredItem<SimpleItems.Pack> SLIM_CIGARETTE_PACK = ITEMS.register("slim_cigarette_pack", () -> new SimpleItems.Pack(p(), SLIM_CIGARETTE));

    // ================================================================== tobacco: accessories

    public static final DeferredItem<Item> ROLLING_PAPER = simple("rolling_paper");
    public static final DeferredItem<Item> FILTER = simple("filter");
    public static final DeferredItem<Item> MATCHES = simple("matches");
    public static final DeferredItem<LighterItem> LIGHTER = ITEMS.register("lighter", () -> new LighterItem(p().durability(64)));
    public static final DeferredItem<Item> CIGAR_CUTTER = ITEMS.register("cigar_cutter", () -> new Item(p().durability(128)));
    public static final DeferredItem<Item> GOLDEN_CIGAR_CUTTER = ITEMS.register("golden_cigar_cutter", () -> new Item(p().durability(512).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> CIGARETTE_HOLDER = ITEMS.register("cigarette_holder", () -> new Item(p().stacksTo(1)));
    public static final DeferredItem<Item> GOLDEN_CIGARETTE_HOLDER = ITEMS.register("golden_cigarette_holder", () -> new Item(p().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<CaseItem> CIGARETTE_CASE = ITEMS.register("cigarette_case", () -> new CaseItem(p(), 20, ModTags.CIGARETTES));
    public static final DeferredItem<CaseItem> CIGAR_CASE = ITEMS.register("cigar_case", () -> new CaseItem(p(), 5, ModTags.CIGARS));
    public static final DeferredItem<CaseItem> SNUFF_BOX = ITEMS.register("snuff_box", () -> new CaseItem(p(), 10, ModTags.SNUFFS));
    public static final DeferredItem<CaseItem> SNUS_BOX = ITEMS.register("snus_box", () -> new CaseItem(p(), 20, ModTags.POUCHES));
    public static final DeferredItem<SimpleItems.Smoker> SMOKER = ITEMS.register("smoker", () -> new SimpleItems.Smoker(p()));
    public static final DeferredItem<SimpleItems.Magnifier> MAGNIFIER = ITEMS.register("magnifier", () -> new SimpleItems.Magnifier(p()));
    public static final DeferredItem<SimpleItems.Notebook> WITHDRAWAL_NOTEBOOK = ITEMS.register("withdrawal_notebook", () -> new SimpleItems.Notebook(p(), false));
    public static final DeferredItem<SimpleItems.Notebook> SOBRIETY_NOTEBOOK = ITEMS.register("sobriety_notebook", () -> new SimpleItems.Notebook(p(), true));
    public static final DeferredItem<ch.rere232.tobacco.quest.QuestBookItem> QUEST_BOOK = ITEMS.register("quest_book",
            () -> new ch.rere232.tobacco.quest.QuestBookItem(p()));

    // ================================================================== alcohol: agriculture & ingredients (section 13)

    public static final DeferredItem<ItemNameBlockItem> BARLEY_SEEDS = ITEMS.register("barley_seeds", () -> new ItemNameBlockItem(ModBlocks.BARLEY.get(), p()));
    public static final DeferredItem<Item> BARLEY = simple("barley");
    public static final DeferredItem<Item> SPROUTED_BARLEY = simple("sprouted_barley");
    public static final DeferredItem<Item> MALT = simple("malt");
    public static final DeferredItem<Item> ROASTED_MALT = simple("roasted_malt");
    public static final DeferredItem<Item> HOPS_RHIZOME = simple("hops_rhizome");
    public static final DeferredItem<Item> HOPS = simple("hops");
    public static final DeferredItem<Item> RED_GRAPES = ITEMS.register("red_grapes", () -> new Item(p().food(food(2, 0.3f))));
    public static final DeferredItem<Item> WHITE_GRAPES = ITEMS.register("white_grapes", () -> new Item(p().food(food(2, 0.3f))));
    public static final DeferredItem<ItemNameBlockItem> RICE = ITEMS.register("rice", () -> new ItemNameBlockItem(ModBlocks.RICE.get(), p()));
    public static final DeferredItem<ItemNameBlockItem> AGAVE_PUP = ITEMS.register("agave_pup", () -> new ItemNameBlockItem(ModBlocks.AGAVE.get(), p()));
    public static final DeferredItem<Item> AGAVE_HEART = simple("agave_heart");
    public static final DeferredItem<ItemNameBlockItem> JUNIPER_BERRIES = ITEMS.register("juniper_berries", () -> new ItemNameBlockItem(ModBlocks.JUNIPER_BUSH.get(), p()));
    public static final DeferredItem<ItemNameBlockItem> WORMWOOD_SEEDS = ITEMS.register("wormwood_seeds", () -> new ItemNameBlockItem(ModBlocks.WORMWOOD.get(), p()));
    public static final DeferredItem<Item> WORMWOOD = simple("wormwood");
    public static final DeferredItem<ItemNameBlockItem> ANISE_SEEDS = ITEMS.register("anise_seeds", () -> new ItemNameBlockItem(ModBlocks.ANISE.get(), p()));
    public static final DeferredItem<Item> ANISE = simple("anise");
    public static final DeferredItem<Item> CHERRIES = ITEMS.register("cherries", () -> new Item(p().food(food(2, 0.4f))));
    public static final DeferredItem<Item> YEAST = simple("yeast");
    public static final DeferredItem<Item> MARC = simple("marc");
    public static final DeferredItem<Item> SPENT_GRAIN = simple("spent_grain");
    public static final DeferredItem<Item> CORK = simple("cork");
    public static final DeferredItem<SimpleItems.Liquid> WORT = ITEMS.register("wort", () -> new SimpleItems.Liquid(p()));
    public static final DeferredItem<SimpleItems.Liquid> MASH = ITEMS.register("mash", () -> new SimpleItems.Liquid(p()));
    public static final DeferredItem<SimpleItems.Liquid> WASH = ITEMS.register("wash", () -> new SimpleItems.Liquid(p()));

    /** Bar counter tool for cocktails. */
    public static final DeferredItem<Item> SHAKER = ITEMS.register("shaker", () -> new Item(p().durability(256)));
    public static final DeferredItem<Item> MUG = simple("mug");
    public static final DeferredItem<Item> WINE_GLASS = simple("wine_glass");
    public static final DeferredItem<Item> SHOT_GLASS = simple("shot_glass");
    public static final DeferredItem<Item> GOLDEN_MUG = ITEMS.register("golden_mug", () -> new Item(p().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<SimpleItems.Canteen> CANTEEN = ITEMS.register("canteen", () -> new SimpleItems.Canteen(p()));
    public static final DeferredItem<SimpleItems.Keg> KEG = ITEMS.register("keg", () -> new SimpleItems.Keg(ModBlocks.KEG.get(), p()));

    private static FoodProperties food(int n, float s) {
        return new FoodProperties.Builder().nutrition(n).saturationModifier(s).build();
    }

    // ================================================================== drinks (section 12)

    /** id -> color, alcoholic. Order = creative tab and collector order. */
    public static final Map<String, DeferredItem<DrinkItem>> DRINKS = new LinkedHashMap<>();
    public static final List<String> ALCOHOLIC = List.of(
            "mead", "cider", "berry_wine", "blonde_beer", "wheat_beer", "amber_beer", "stout", "ipa", "nether_beer",
            "red_wine", "white_wine", "rose_wine", "sparkling_wine", "mulled_wine", "grand_cru", "sake",
            "vodka", "whisky", "single_malt", "white_rum", "aged_rum", "gin", "tequila", "kirsch", "apple_brandy", "marc_brandy",
            "absinthe", "pastis", "fire_water", "chorus_liqueur", "mint_liqueur", "cocoa_cream", "glow_berry_liqueur",
            "mojito", "gin_tonic", "grog", "sailors_coffee", "rotgut");
    public static final List<String> SOFT = List.of("alcohol_free_beer", "red_grape_juice", "white_grape_juice", "apple_juice",
            "cherry_juice", "sparkling_water", "mint_tea");

    private static final Map<String, Integer> COLORS = new LinkedHashMap<>();

    static {
        int[] alc = {0xE0B040, 0xE8C060, 0x9C1F3A, 0xF2C14E, 0xF5D77A, 0xC47A2C, 0x3A2418, 0xE09A3A, 0x9E2A2A,
                0x7A1030, 0xEDE2A0, 0xF09AA6, 0xF4E8B0, 0x8E2A20, 0x5E0A22, 0xF0EEE0,
                0xF2F6F8, 0xC27A2E, 0xA35A1E, 0xF2F0E8, 0x8A4A1C, 0xE8F2F4, 0xF0E6B0, 0xF4F0F0, 0xD89A4A, 0xE6D8B0,
                0x9CCB3A, 0xE8D890, 0xFF7A1A, 0xB07CC6, 0x2EBD6B, 0x6B3E26, 0xF5C542,
                0xC8F0B0, 0xDDEFF2, 0xB86A2A, 0x4A2A18, 0x8A8A6A};
        int[] soft = {0xF2D27A, 0x6A1A3A, 0xE6E0A0, 0xE8C060, 0xB01A2A, 0xE8F4FA, 0x9CCB6A};
        for (int i = 0; i < ALCOHOLIC.size(); i++) COLORS.put(ALCOHOLIC.get(i), alc[i]);
        for (int i = 0; i < SOFT.size(); i++) COLORS.put(SOFT.get(i), soft[i]);
        COLORS.forEach((id, color) -> {
            boolean alcoholic = ALCOHOLIC.contains(id);
            Supplier<DrinkItem> sup = () -> new DrinkItem(p().rarity(id.equals("grand_cru") || id.equals("single_malt") ? Rarity.RARE : Rarity.COMMON),
                    color, alcoholic, DrinkItem.Vessel.BOTTLE);
            DRINKS.put(id, ITEMS.register(id, sup));
        });
    }

    public static DrinkItem drink(String id) {
        return DRINKS.get(id).get();
    }

    // ================================================================== block items

    public static final Map<String, DeferredItem<BlockItem>> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (var b : ModBlocks.WITH_ITEM) {
            BLOCK_ITEMS.put(b.getId().getPath(), ITEMS.registerSimpleBlockItem(b));
        }
    }

    public static Item block(String id) {
        return BLOCK_ITEMS.get(id).get();
    }
}
