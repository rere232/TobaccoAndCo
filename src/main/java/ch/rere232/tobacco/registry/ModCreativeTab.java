package ch.rere232.tobacco.registry;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.Quality;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Two tabs: tobacco ("Tabac & Co") and alcohol ("Cave"). */
public final class ModCreativeTab {
    private ModCreativeTab() {}

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TobaccoMod.MODID);

    private static boolean isAlcohol(Item item) {
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath();
        return item instanceof DrinkItem || ALCOHOL_IDS.contains(id) || id.endsWith("_aging_barrel");
    }

    private static final java.util.Set<String> ALCOHOL_IDS = java.util.Set.of(
            "barley_seeds", "barley", "sprouted_barley", "malt", "roasted_malt", "hops_rhizome", "hops", "red_grapes", "white_grapes",
            "rice", "agave_pup", "agave_heart", "juniper_berries", "wormwood_seeds", "wormwood", "anise_seeds", "anise", "cherries",
            "yeast", "marc", "spent_grain", "cork", "wort", "mash", "wash", "shaker", "mug", "wine_glass", "shot_glass", "golden_mug",
            "canteen", "keg", "trellis", "screw_press", "wooden_vat", "germinator", "brew_kettle", "pot_still", "bar_counter",
            "hydraulic_press", "steel_vat", "distillation_column", "bottler", "beer_tap", "wine_cellar", "liquid_tank", "sobriety_notebook");

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.tobacco"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .icon(() -> ModItems.ROLLED_CIGARETTE.get().getDefaultInstance())
            .displayItems((params, out) -> {
                for (DeferredHolder<Item, ? extends Item> h : ModItems.ITEMS.getEntries()) {
                    Item item = h.get();
                    if (isAlcohol(item)) continue;
                    if (item == ModItems.GREEN_TOBACCO_LEAF.get() || item == ModItems.DRIED_TOBACCO_LEAF.get()
                            || item == ModItems.FERMENTED_TOBACCO_LEAF.get() || item == ModItems.CHOPPED_TOBACCO.get()) {
                        for (Variety v : Variety.values()) {
                            ItemStack s = new ItemStack(item);
                            s.set(ModDataComponents.VARIETY.get(), v);
                            out.accept(s);
                        }
                        continue;
                    }
                    out.accept(item);
                }
                ItemStack s = new ItemStack(ModItems.FERMENTED_TOBACCO_LEAF.get());
                s.set(ModDataComponents.VARIETY.get(), Variety.CRIOLLO);
                s.set(ModDataComponents.QUALITY.get(), Quality.S);
                out.accept(s);
            }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CELLAR = TABS.register("cellar", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.tobacco.cellar"))
            .withTabsBefore(MAIN.getKey())
            .icon(() -> ModItems.drink("red_wine").getDefaultInstance())
            .displayItems((params, out) -> {
                for (DeferredHolder<Item, ? extends Item> h : ModItems.ITEMS.getEntries()) {
                    if (isAlcohol(h.get())) out.accept(h.get());
                }
            }).build());
}
