package ch.rere232.tobacco;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import ch.rere232.tobacco.alcohol.AlcoholSystem;
import ch.rere232.tobacco.command.TobaccoCommand;
import ch.rere232.tobacco.network.ModNetwork;
import ch.rere232.tobacco.nicotine.NicotineSystem;
import ch.rere232.tobacco.product.ProductManager;
import ch.rere232.tobacco.quest.QuestManager;
import ch.rere232.tobacco.quest.QuestSystem;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModBlockEntities;
import ch.rere232.tobacco.registry.ModBlocks;
import ch.rere232.tobacco.registry.ModCreativeTab;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModGameRules;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModLootModifiers;
import ch.rere232.tobacco.registry.ModMenus;
import ch.rere232.tobacco.registry.ModRecipes;
import ch.rere232.tobacco.registry.ModSounds;
import ch.rere232.tobacco.registry.ModTriggers;
import ch.rere232.tobacco.registry.ModVillagers;
import ch.rere232.tobacco.world.EffectEvents;
import ch.rere232.tobacco.world.MobEvents;
import ch.rere232.tobacco.world.TradeEvents;
import ch.rere232.tobacco.world.VillageInjection;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(TobaccoMod.MODID)
public class TobaccoMod {
    public static final String MODID = "tobacco";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TobaccoMod(IEventBus modBus, ModContainer container) {
        ModDataComponents.COMPONENTS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModRecipes.TYPES.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModLootModifiers.SERIALIZERS.register(modBus);
        ModLootModifiers.FUNCTIONS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModTriggers.TRIGGERS.register(modBus);
        ModVillagers.POIS.register(modBus);
        ModVillagers.PROFESSIONS.register(modBus);
        ModCreativeTab.TABS.register(modBus);

        modBus.addListener(ModNetwork::register);
        modBus.addListener(ModBlockEntities::registerCapabilities);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(ModGameRules::register));

        container.registerConfig(ModConfig.Type.SERVER, TobaccoConfig.SERVER_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, TobaccoConfig.CLIENT_SPEC);

        NeoForge.EVENT_BUS.register(NicotineSystem.class);
        NeoForge.EVENT_BUS.register(AlcoholSystem.class);
        NeoForge.EVENT_BUS.register(EffectEvents.class);
        NeoForge.EVENT_BUS.register(MobEvents.class);
        NeoForge.EVENT_BUS.register(TradeEvents.class);
        NeoForge.EVENT_BUS.register(VillageInjection.class);
        NeoForge.EVENT_BUS.register(QuestSystem.class);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> TobaccoCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> {
            e.addListener(ProductManager.SMOKABLES);
            e.addListener(ProductManager.DRINKS);
            e.addListener(QuestManager.INSTANCE);
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
