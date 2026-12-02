package ch.rere232.tobacco.alcohol;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.network.ModNetwork;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.nicotine.NicotineSystem;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModSounds;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Blood alcohol, drunkenness stages, coma, hangover, liver health, dependency and quitting (sections 15 and 17).
 */
public final class AlcoholSystem {
    private AlcoholSystem() {}

    private static final long DAY = NicotineSystem.DAY;
    private static final ResourceLocation LIVER_MOD = TobaccoMod.id("liver_health");

    private static AlcoholData data(Player p) {
        return p.getData(ModAttachments.ALCOHOL);
    }

    private static boolean enabled() {
        return TobaccoConfig.ALCOHOL_ENABLED.getAsBoolean();
    }

    /** One serving: eating first cuts the peak by 30%, tolerance by up to 30%. */
    public static void drink(ServerPlayer sp, float points, boolean cleanAid) {
        if (!enabled()) return;
        AlcoholData d = data(sp);
        long now = sp.level().getGameTime();
        float amount = points * (d.lastAte >= 0 && now - d.lastAte < 2400 ? 0.7f : 1f) * (1f - 0.3f * d.tolerance / 100f);
        d.setBac(d.bac + amount);
        if (TobaccoConfig.ALCOHOL_ADDICTION_ENABLED.getAsBoolean() && !cleanAid) {
            float speed = TobaccoConfig.realism().addiction;
            if (d.lastDrink >= 0 && now - d.lastDrink < DAY) d.setTolerance(d.tolerance + points * 0.2f * speed);
            d.setCumulative(d.cumulative + points * speed);
            int s = d.stageFromCumulative();
            if (s > d.stage) d.setStage(s);
            if (d.cleanTicks > 0) d.cleanTicks /= 2;
            d.lastDrink = now;
        }
        if (cleanAid) d.aidUsed = true;
        ModNetwork.sync(sp);
    }

    public static void relieve(ServerPlayer sp, int seconds) {
        AlcoholData d = data(sp);
        d.reliefUntil = Math.max(d.reliefUntil, sp.level().getGameTime() + seconds * 20L);
    }

    public static boolean inWithdrawal(Player p) {
        AlcoholData d = data(p);
        long now = p.level().getGameTime();
        if (d.stage <= 0 || d.lastDrink < 0 || d.reliefUntil > now || d.bac >= 20) return false;
        return now - d.lastDrink > NicotineData.WITHDRAWAL_DELAY_DAYS[d.stage] * DAY;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0 || sp.isSpectator() || !enabled()) return;
        AlcoholData d = data(sp);
        long now = sp.level().getGameTime();

        if (d.tolerance > 0 && (d.lastDrink < 0 || now - d.lastDrink > DAY)) d.setTolerance(d.tolerance - 5f / (DAY / 20f));

        tickDrunkenness(sp, d, now);
        if (d.bac > 0) d.setBac(d.bac - 1f / 15f);
        tickLiver(sp, d, now);
        if (TobaccoConfig.ALCOHOL_ADDICTION_ENABLED.getAsBoolean() && d.stage > 0) tickDependency(sp, d, now);
        if (sp.hasEffect(ModEffects.HANGOVER) && sp.level().isDay() && sp.level().canSeeSky(sp.blockPosition())) {
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false, true));
        }
        if (d.steelLiver && !sp.hasEffect(ModEffects.STEEL_LIVER)) sp.addEffect(new MobEffectInstance(ModEffects.STEEL_LIVER, -1, 0, true, false, true));
        if (sp.getData(ModAttachments.NICOTINE).newLungs() && !sp.hasEffect(ModEffects.NEW_LUNGS)) {
            sp.addEffect(new MobEffectInstance(ModEffects.NEW_LUNGS, -1, 0, true, false, true));
        }
    }

    private static void tickDrunkenness(ServerPlayer sp, AlcoholData d, long now) {
        int stage = d.drunkStage();
        if (stage >= 5 && TobaccoConfig.ALCOHOL_COMA.getAsBoolean() && !d.inComa(now)) {
            d.comaUntil = now + 600;
            sp.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 600, 0, false, false));
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 6, false, false));
            sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 4, false, false));
            sp.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, 4, false, false));
            sp.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 250, false, false));
            sp.displayClientMessage(Component.translatable("message.tobacco.coma"), true);
            ModTriggers.fire(sp, "black_hole");
            ModNetwork.sync(sp);
            return;
        }
        if (d.comaUntil > 0 && !d.inComa(now)) {
            d.comaUntil = -1;
            d.setBac(Math.min(d.bac, 90));
            sp.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 1));
            ModNetwork.sync(sp);
        }
        if (d.inComa(now)) return;
        if (stage == 1) { // tipsy: Courage I and Conviviality on the house
            sp.addEffect(new MobEffectInstance(ModEffects.COURAGE, 60, 0, true, false, true));
            sp.addEffect(new MobEffectInstance(ModEffects.CONVIVIALITY, 60, 0, true, false, true));
        }
        if (stage >= 2) sp.addEffect(new MobEffectInstance(ModEffects.DRUNKENNESS, 60, Math.min(2, stage - 2), true, false, true));
        if (stage >= 3) {
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false, true));
            if (sp.getRandom().nextInt(1200) < 60 && !sp.getMainHandItem().isEmpty()) {
                // 5% per minute to drop what is in hand
                ItemStack held = sp.getMainHandItem().copy();
                sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                sp.drop(held, true);
            }
            if (sp.getVehicle() instanceof Boat boat) {
                d.boatDistance += (float) boat.getDeltaMovement().horizontalDistance() * 20;
                if (d.boatDistance >= 100) ModTriggers.fire(sp, "tipsy_captain");
            }
        }
        if (stage >= 4) {
            sp.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, true, false, true));
            if (sp.getRandom().nextInt(20) == 0) sp.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, true, false, true));
        }
        if (stage >= 2 && sp.getRandom().nextInt(90) == 0) {
            sp.level().playSound(null, sp.blockPosition(), ModSounds.HICCUP.value(), SoundSource.PLAYERS, 0.6f, 1f);
        }
    }

    private static void tickLiver(ServerPlayer sp, AlcoholData d, long now) {
        if (!TobaccoConfig.LIVER_HEALTH_ENABLED.getAsBoolean()) {
            NicotineSystem.applyHeartPenalty(sp, LIVER_MOD, 0);
            return;
        }
        if (d.bac > 40) d.setLiverHealth(d.liverHealth - 0.02f * TobaccoConfig.realism().harm);
        if (d.liverHealth < 100) {
            if (d.lastLiverRegen < 0) d.lastLiverRegen = now;
            boolean soberDay = d.lastDrink < 0 || now - d.lastDrink > DAY;
            if (soberDay && now - d.lastLiverRegen >= DAY) {
                d.setLiverHealth(d.liverHealth + 2);
                d.lastLiverRegen = now;
            }
        }
        int tier = d.liverTier();
        NicotineSystem.applyHeartPenalty(sp, LIVER_MOD, tier >= 3 ? -8 : tier >= 2 ? -4 : 0);
        if (tier >= 3 && now % 12000 < 20) sp.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
    }

    private static void tickDependency(ServerPlayer sp, AlcoholData d, long now) {
        if (inWithdrawal(sp)) {
            sp.addEffect(new MobEffectInstance(ModEffects.ALCOHOL_WITHDRAWAL, 60, d.stage - 1, true, false, true));
            sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, d.stage >= 4 ? 1 : 0, true, false, true));
        }
        if (d.lastDrink >= 0 && now - d.lastDrink >= 20) {
            d.cleanTicks += d.aidUsed ? 16 : 20;
            if (d.cleanTicks >= NicotineData.QUIT_DAYS[d.stage] * DAY) {
                d.stage--;
                d.cleanTicks = 0;
                d.aidUsed = false;
                d.cumulative = d.stage == 0 ? 0 : NicotineData.STAGE_THRESHOLDS[d.stage - 1];
                sp.displayClientMessage(Component.translatable("message.tobacco.alcohol_stage_down",
                        Component.translatable("stage.tobacco.alcohol." + d.stage)), false);
                if (d.stage == 0 && d.maxStage >= 4 && !d.steelLiver) {
                    d.steelLiver = true;
                    ModTriggers.fire(sp, "new_liver");
                }
            }
        }
        if (d.maxStage >= 2 && d.lastDrink >= 0 && now - d.lastDrink >= 14 * DAY) ModTriggers.fire(sp, "sobriety");
    }

    // ------------------------------------------------------------------ events

    /** Hangover if the night started above 40; sleeping drunk always means a hangover but resets blood alcohol. */
    @SubscribeEvent
    public static void onWake(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.wakeImmediately() || !enabled()) return;
        AlcoholData d = data(sp);
        if (d.maxBacSinceSleep > 40 || d.bac >= 40) {
            sp.addEffect(new MobEffectInstance(ModEffects.HANGOVER, 12000, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 12000, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 12000, 0));
            ModTriggers.fire(sp, "rough_morning");
        }
        if (d.bac > 0) d.bac = 0;
        d.maxBacSinceSleep = 0;
        long now = sp.level().getGameTime();
        if (TobaccoConfig.LIVER_HEALTH_ENABLED.getAsBoolean() && (d.lastDrink < 0 || now - d.lastDrink > DAY / 2)) d.setLiverHealth(d.liverHealth + 2);
        ModNetwork.sync(sp);
    }

    /** Food before drinking; hangover remedies; liver tier 1 cuts saturation; "Foie d'acier" adds 10%. */
    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack item = event.getItem();
        AlcoholData d = data(sp);
        FoodProperties food = item.getFoodProperties(sp);
        if (food != null) {
            d.markAte(sp.level().getGameTime());
            float sat = food.saturation();
            if (TobaccoConfig.LIVER_HEALTH_ENABLED.getAsBoolean() && d.liverTier() >= 1) {
                sp.getFoodData().setSaturation(Math.max(0, sp.getFoodData().getSaturationLevel() - sat * 0.2f));
            }
            if (d.steelLiver) sp.getFoodData().setSaturation(Math.min(sp.getFoodData().getFoodLevel(), sp.getFoodData().getSaturationLevel() + sat * 0.1f));
        }
        boolean water = item.is(Items.POTION) && item.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
        if (water || item.is(Items.MUSHROOM_STEW) || item.is(Items.BEETROOT_SOUP)) sp.removeEffect(ModEffects.HANGOVER);
    }

    /** Liver below 40: healing is 25% less effective. */
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player p && !p.level().isClientSide && TobaccoConfig.LIVER_HEALTH_ENABLED.getAsBoolean()
                && data(p).liverTier() >= 2) {
            event.setAmount(event.getAmount() * 0.75f);
        }
    }

    /** A horse refuses to move under a dead-drunk rider. */
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (e.level().isClientSide || !(e instanceof AbstractHorse horse)) return;
        if (horse.getControllingPassenger() instanceof Player p && data(p).bac() >= 80) {
            Vec3 v = horse.getDeltaMovement();
            horse.setDeltaMovement(0, v.y, 0);
        }
    }

    /** Optional: garble the chat of drunk players. */
    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        if (!TobaccoConfig.DRUNK_CHAT.getAsBoolean()) return;
        float bac = data(event.getPlayer()).bac();
        if (bac < 40) return;
        event.setMessage(Component.literal(slur(event.getRawText(), bac, event.getPlayer().getRandom())));
    }

    static String slur(String text, float bac, net.minecraft.util.RandomSource r) {
        StringBuilder sb = new StringBuilder();
        float chance = (bac - 30) / 140f;
        for (char c : text.toCharArray()) {
            sb.append(c);
            if (c == 's' && r.nextFloat() < 0.6f) sb.append('h');
            else if (Character.isLetter(c) && r.nextFloat() < chance) sb.append(c);
        }
        if (r.nextFloat() < chance) sb.append(" *hic*");
        return sb.toString();
    }
}
