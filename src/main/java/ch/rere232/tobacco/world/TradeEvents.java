package ch.rere232.tobacco.world;

import java.util.List;
import java.util.function.Supplier;

import ch.rere232.tobacco.content.BarrelWood;
import ch.rere232.tobacco.content.Genetics;
import ch.rere232.tobacco.content.Variety;
import ch.rere232.tobacco.item.DrinkItem;
import ch.rere232.tobacco.item.Quality;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModBlocks;
import ch.rere232.tobacco.registry.ModDataComponents;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModItems;
import ch.rere232.tobacco.registry.ModTriggers;
import ch.rere232.tobacco.registry.ModVillagers;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/** Villager trades (sections 8 and 17) and price modifiers (sections 5, 9 and 15). */
public final class TradeEvents {
    private TradeEvents() {}

    private static VillagerTrades.ItemListing sell(Supplier<ItemStack> stack, int emeralds, int uses, int xp) {
        return (trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, emeralds), stack.get(), uses, xp, 0.05f);
    }

    private static VillagerTrades.ItemListing sell(Supplier<? extends Item> item, int count, int emeralds, int uses, int xp) {
        return sell(() -> new ItemStack(item.get(), count), emeralds, uses, xp);
    }

    private static VillagerTrades.ItemListing buy(Supplier<? extends Item> item, int count, int emeralds, int uses, int xp) {
        return (trader, random) -> new MerchantOffer(new ItemCost(item.get(), count), new ItemStack(Items.EMERALD, emeralds), uses, xp, 0.05f);
    }

    private static ItemStack drink(String id) {
        ItemStack s = new ItemStack(ModItems.drink(id));
        s.set(ModDataComponents.VESSEL.get(), DrinkItem.Vessel.BOTTLE);
        return s;
    }

    private static ItemStack gradedSeeds(Variety v, int grade) {
        ItemStack s = new ItemStack(ModItems.SEEDS.get(v).get(), 2);
        s.set(ModDataComponents.GENETICS.get(), new Genetics(grade, grade == 5 ? 4 : 5, grade, false));
        return s;
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        VillagerProfession prof = event.getType();
        Int2ObjectMap<List<VillagerTrades.ItemListing>> t = event.getTrades();
        if (prof == ModVillagers.TOBACCO_PLANTER.get()) {
            t.get(1).add(buy(ModItems.GREEN_TOBACCO_LEAF, 16, 1, 16, 2));
            t.get(1).add(sell(ModItems.SEEDS.get(Variety.VIRGINIA), 4, 1, 12, 1));
            t.get(1).add(sell(ModItems.SEEDS.get(Variety.BURLEY), 4, 1, 12, 1));
            t.get(2).add(buy(ModItems.DRIED_TOBACCO_LEAF, 12, 1, 16, 10));
            t.get(2).add(sell(ModItems.SEEDS.get(Variety.ORIENTAL), 3, 2, 12, 5));
            t.get(3).add(sell(ModItems.SEEDS.get(Variety.CRIOLLO), 3, 4, 12, 10));
            t.get(3).add(sell(ModItems.SEEDS.get(Variety.RUSTICA), 3, 4, 12, 10));
            t.get(4).add(sell(ModItems.MAGNIFIER, 1, 6, 4, 15));
            t.get(4).add(sell(() -> gradedSeeds(Variety.VIRGINIA, 4), 10, 6, 15));
            t.get(5).add(sell(() -> gradedSeeds(Variety.CRIOLLO, 5), 20, 3, 30));
        } else if (prof == ModVillagers.TOBACCONIST.get()) {
            t.get(1).add(sell(ModItems.MATCHES, 8, 1, 16, 1));
            t.get(1).add(sell(ModItems.ROLLING_PAPER, 12, 1, 16, 1));
            t.get(1).add(buy(ModItems.CIGARETTE_PACK, 1, 3, 12, 2));
            t.get(2).add(sell(ModItems.PORTION_SNUS, 4, 2, 12, 5));
            t.get(2).add(sell(ModItems.CIGARILLO, 2, 2, 12, 5));
            t.get(2).add(buy(ModItems.CLASSIC_CIGAR, 1, 2, 12, 10));
            t.get(3).add(buy(ModItems.CHOPPED_TOBACCO, 16, 1, 16, 10));
            t.get(3).add(sell(ModItems.MANUFACTURING_PLANS, 1, 12, 3, 15));
            t.get(4).add(sell(ModItems.LUXURY_CIGAR, 1, 10, 6, 15));
            t.get(5).add(sell(ModItems.GOLDEN_CIGAR_CUTTER, 1, 24, 3, 30));
        } else if (prof == ModVillagers.WINEMAKER.get()) {
            t.get(1).add(buy(ModItems.RED_GRAPES, 16, 1, 16, 2));
            t.get(1).add(buy(() -> Items.GLASS_BOTTLE, 8, 1, 16, 2));
            t.get(1).add(sell(ModItems.WHITE_GRAPES, 4, 1, 12, 1));
            t.get(1).add(sell(ModItems.YEAST, 4, 1, 16, 1));
            t.get(2).add(sell(() -> drink("red_wine"), 3, 12, 5));
            t.get(2).add(sell(() -> drink("white_wine"), 3, 12, 5));
            t.get(3).add(sell(() -> new ItemStack(ModBlocks.AGING_BARRELS.get(BarrelWood.CHERRY).get()), 8, 4, 10));
            t.get(4).add(sell(() -> drink("sparkling_wine"), 6, 6, 15));
            t.get(5).add(sell(() -> {
                ItemStack s = drink("grand_cru");
                s.set(ModDataComponents.QUALITY.get(), Quality.S);
                return s;
            }, 24, 3, 30));
        } else if (prof == ModVillagers.TAVERN_KEEPER.get()) {
            t.get(1).add(sell(ModItems.MUG, 3, 1, 16, 1));
            t.get(1).add(sell(ModItems.HOPS, 6, 1, 16, 1));
            t.get(1).add(buy(() -> ModItems.drink("blonde_beer"), 1, 1, 16, 2));
            t.get(2).add(sell(() -> drink("amber_beer"), 2, 12, 5));
            t.get(2).add(sell(() -> drink("stout"), 2, 12, 5));
            t.get(2).add(buy(() -> ModItems.drink("whisky"), 1, 3, 12, 10));
            t.get(3).add(sell(ModItems.SHAKER, 1, 6, 4, 10));
            t.get(3).add(sell(() -> drink("mojito"), 4, 8, 10));
            t.get(4).add(sell(() -> drink("gin_tonic"), 4, 8, 15));
            t.get(5).add(sell(() -> drink("single_malt"), 20, 3, 30));
        } else if (prof == VillagerProfession.CLERIC) {
            t.get(2).add(sell(ModItems.WITHDRAWAL_NOTEBOOK, 1, 4, 4, 10));
            t.get(3).add(sell(ModItems.SOBRIETY_NOTEBOOK, 1, 4, 4, 10));
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().add(sell(ModItems.SEEDS.get(Variety.VIRGINIA), 3, 1, 8, 1));
        event.getGenericTrades().add(sell(ModItems.MATCHES, 8, 1, 12, 1));
        event.getGenericTrades().add(sell(ModItems.BARLEY_SEEDS, 4, 1, 8, 1));
        event.getRareTrades().add(sell(ModItems.SEEDS.get(Variety.CRIMSON), 2, 8, 4, 1));
        event.getRareTrades().add(sell(ModItems.SEEDS.get(Variety.CHORUS), 2, 10, 4, 1));
        event.getRareTrades().add(sell(ModItems.CHORUS_MOLASSES, 2, 6, 4, 1));
        event.getRareTrades().add(sell(ModItems.GLOW_BERRY_MOLASSES, 2, 5, 4, 1));
    }

    /**
     * Price modifiers applied when trading starts (vanilla resets them when trading stops):
     * bad breath +10%, conviviality -10/-20%, healthy non-smoker -5%, cigar prestige -10% at the tobacconist.
     */
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getTarget() instanceof Villager v) || !(event.getEntity() instanceof ServerPlayer sp)) return;
        if (v.isBaby() || v.getOffers().isEmpty() || v.isTrading()) return;
        float pct = 0;
        if (sp.hasEffect(ModEffects.BAD_BREATH)) pct += 0.10f;
        int conv = ModEffects.level(sp, ModEffects.CONVIVIALITY);
        if (conv >= 0) pct -= conv >= 1 ? 0.20f : 0.10f;
        NicotineData d = sp.getData(ModAttachments.NICOTINE);
        if (d.stage() == 0 && d.lungHealth() >= 100) pct -= 0.05f;
        long sinceCigar = sp.level().getGameTime() - sp.getData(ModAttachments.STATS).lastCigar();
        if (v.getVillagerData().getProfession() == ModVillagers.TOBACCONIST.get() && sp.getData(ModAttachments.STATS).lastCigar() >= 0 && sinceCigar < 6000) {
            pct -= 0.10f;
        }
        if (pct == 0) return;
        for (MerchantOffer offer : v.getOffers()) {
            int base = offer.getBaseCostA().getCount();
            int diff = Math.round(base * pct);
            if (diff == 0) diff = pct > 0 ? 1 : -1;
            offer.addToSpecialPriceDiff(diff);
        }
    }

    @SubscribeEvent
    public static void onTrade(TradeWithVillagerEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && event.getAbstractVillager() instanceof Villager v
                && v.getVillagerData().getProfession() == ModVillagers.TOBACCONIST.get()) {
            ModTriggers.fire(sp, "tobacco_shop");
        }
    }
}
