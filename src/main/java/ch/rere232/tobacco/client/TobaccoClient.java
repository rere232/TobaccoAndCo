package ch.rere232.tobacco.client;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.SimpleItems;
import ch.rere232.tobacco.nicotine.ClientNicotine;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModMenus;
import ch.rere232.tobacco.registry.ModTags;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = TobaccoMod.MODID, dist = Dist.CLIENT)
public class TobaccoClient {
    private static boolean warningShown;

    public TobaccoClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        SimpleItems.hasMagnifier = ClientEffects::hasMagnifier;

        modBus.addListener((RegisterMenuScreensEvent e) -> {
            e.register(ModMenus.MACHINE.get(), MachineScreen::new);
            e.register(ModMenus.STATION.get(), SimpleScreens.Station::new);
            e.register(ModMenus.CASE.get(), SimpleScreens.Case::new);
        });
        modBus.addListener((RegisterGuiLayersEvent e) -> {
            e.registerAbove(VanillaGuiLayers.FOOD_LEVEL, TobaccoMod.id("nicotine"), Hud.NICOTINE);
            e.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, TobaccoMod.id("alcohol"), Hud.ALCOHOL);
            e.registerBelow(VanillaGuiLayers.HOTBAR, TobaccoMod.id("withdrawal_vignette"), Hud.VIGNETTE);
            e.registerAboveAll(TobaccoMod.id("coma"), Hud.COMA);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(ModBlockEntities.DRYING_RACK.get(), DryingRackRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.HOOKAH.get(), Renderers.Hookah::new);
        });
        modBus.addListener(TobaccoClient::addLayers);
        modBus.addListener(TobaccoClient::itemColors);
        modBus.addListener(TobaccoClient::decorations);
        modBus.addListener(TobaccoClient::clientSetup);

        NeoForge.EVENT_BUS.addListener(TobaccoClient::onScreenOpening);
        NeoForge.EVENT_BUS.register(ClientEffects.class);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation vessel = TobaccoMod.id("vessel");
            for (var d : ModItems.DRINKS.values()) {
                ItemProperties.register(d.get(), vessel, (stack, level, entity, seed) -> DrinkItem.vessel(stack).ordinal() * 0.25f);
            }
        });
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model model : event.getSkins()) {
            if (event.getSkin(model) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new Renderers.Smoking(renderer));
            }
        }
    }

    /** Leaves are tinted by variety; drinks and brewing liquids by the drink's colour (layer 1). */
    private static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> {
            Variety v = stack.getOrDefault(ModDataComponents.VARIETY.get(), Variety.VIRGINIA);
            if (stack.is(ModItems.GREEN_TOBACCO_LEAF.get())) return v.leafColor;
            if (stack.is(ModItems.DRIED_TOBACCO_LEAF.get())) return v.driedColor();
            return v.fermentedColor();
        }, ModItems.GREEN_TOBACCO_LEAF.get(), ModItems.DRIED_TOBACCO_LEAF.get(), ModItems.FERMENTED_TOBACCO_LEAF.get(),
                ModItems.CHOPPED_TOBACCO.get(), ModItems.TOBACCO_POWDER.get());

        Item[] drinks = ModItems.DRINKS.values().stream().map(d -> (Item) d.get()).toArray(Item[]::new);
        event.register((stack, layer) -> layer == 1 && stack.getItem() instanceof DrinkItem d ? 0xFF000000 | d.color() : -1, drinks);

        event.register((stack, layer) -> {
            if (layer != 1) return -1;
            ResourceLocation t = stack.get(ModDataComponents.TARGET.get());
            Item target = t == null ? null : BuiltInRegistries.ITEM.getOptional(t).orElse(null);
            int base = target instanceof DrinkItem d ? d.color() : 0xC8A050;
            // brewing liquids are a bit darker and cloudier than the finished drink
            int r = ((base >> 16) & 255) * 3 / 4, g = ((base >> 8) & 255) * 3 / 4, b = (base & 255) * 3 / 4;
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }, ModItems.WORT.get(), ModItems.MASH.get(), ModItems.WASH.get());
    }

    /** During a craving, the mod's products glow in the inventory (section 9). */
    private static void decorations(RegisterItemDecorationsEvent event) {
        for (var h : ModItems.ITEMS.getEntries()) {
            Item item = h.get();
            event.register(item, (g, font, stack, x, y) -> {
                if (!ClientNicotine.craving() || !stack.is(ModTags.PRODUCTS)) return false;
                Minecraft mc = Minecraft.getInstance();
                int a = (int) (90 + 60 * Math.sin((mc.player == null ? 0 : mc.player.tickCount) * 0.3));
                int c = (a << 24) | 0xFFD040;
                g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), x, y, x + 16, y + 16, c);
                return false;
            });
        }
    }

    private static void onScreenOpening(ScreenEvent.Opening event) {
        if (!warningShown && event.getNewScreen() instanceof TitleScreen title && TobaccoConfig.WARNING_SCREEN.getAsBoolean()) {
            warningShown = true;
            event.setNewScreen(new WarningScreen(title));
        }
    }
}
