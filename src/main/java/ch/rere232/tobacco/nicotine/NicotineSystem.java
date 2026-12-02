package ch.rere232.tobacco.nicotine;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.alcohol.AlcoholData;
import ch.rere232.tobacco.item.ProductItem;
import ch.rere232.tobacco.item.VapeItem;
import ch.rere232.tobacco.network.ModNetwork;
import ch.rere232.tobacco.registry.ModAttachments;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModSounds;
import ch.rere232.tobacco.registry.ModTriggers;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Nicotine, tolerance, dependency, withdrawal, lung health and quitting (sections 5 and 9).
 * Ticks once per second per player: cheap, no scans except the cough alert.
 */
public final class NicotineSystem {
    private NicotineSystem() {}

    public static final float NAUSEA_THRESHOLD = 80f;
    public static final float OVERDOSE_THRESHOLD = 100f;
    public static final long DAY = 24000L;
    private static final ResourceLocation LUNG_HEALTH_MOD = TobaccoMod.id("lung_health");

    private static NicotineData data(Player p) {
        return p.getData(ModAttachments.NICOTINE);
    }

    private static boolean addiction() {
        return TobaccoConfig.ADDICTION_ENABLED.getAsBoolean();
    }

    private static boolean health() {
        return TobaccoConfig.HEALTH_ENABLED.getAsBoolean();
    }

    // ------------------------------------------------------------------ doses

    /**
     * One dose. {@code cleanAid} products (patch, gum, 4 mg pouch) count as "without a dose" for quitting
     * but slow the descent by 25%; {@code relief} seconds suppress withdrawal.
     */
    public static void dose(ServerPlayer sp, float nicotine, float harm, boolean smoked, boolean cleanAid, int relief) {
        NicotineData d = data(sp);
        long now = sp.level().getGameTime();
        countDose(d, now);

        float before = d.nicotine;
        d.setNicotine(before + nicotine);
        if (before <= OVERDOSE_THRESHOLD && d.nicotine > OVERDOSE_THRESHOLD) {
            sp.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
        }

        if (addiction()) {
            float speed = TobaccoConfig.ADDICTION_SPEED.get().floatValue() * TobaccoConfig.realism().addiction;
            // tolerance rises with doses taken close together
            if (d.lastDose >= 0 && now - d.lastDose < 6000) d.setTolerance(d.tolerance + nicotine * 0.5f * speed);
            d.setCumulative(d.cumulative + nicotine * speed);
            int fromCumulative = d.stageFromCumulative();
            if (fromCumulative > d.stage) {
                d.setStage(fromCumulative);
                if (d.stage == 4) ModTriggers.fire(sp, "addict");
            }
        }
        if (health()) d.setLungHealth(d.lungHealth - harm * TobaccoConfig.realism().harm);

        if (cleanAid) {
            d.aidUsed = true;
        } else {
            // relapse: halves the quitting counter
            if (d.cleanTicks > 0) d.cleanTicks /= 2;
            d.lastDose = now;
        }
        // long relief (patch) suppresses withdrawal, short relief (gum) only reduces it
        if (relief > 0) relieve(d, now, relief, relief < 600);
        if (smoked) {
            d.lastSmoke = now;
            d.lastLungRegen = now;
            // beginners cough
            if (d.stage == 0 && sp.getRandom().nextFloat() < 0.3f) cough(sp, d, 0);
        }
        d.cravingUntil = -1;
        ModNetwork.sync(sp);
    }

    private static void countDose(NicotineData d, long now) {
        long day = now / DAY;
        if (d.doseDay != day) {
            d.doseDay = day;
            d.dosesToday = 0;
        }
        d.dosesToday++;
    }

    public static int dosesToday(ServerPlayer sp) {
        NicotineData d = data(sp);
        return d.doseDay == sp.level().getGameTime() / DAY ? d.dosesToday : 0;
    }

    private static void relieve(NicotineData d, long now, int seconds, boolean partial) {
        d.reliefUntil = Math.max(d.reliefUntil, now + seconds * 20L);
        d.reliefPartial = partial;
    }

    /** Mint tea and other drinks with relief (they reduce, not suppress, withdrawal). */
    public static void relieve(ServerPlayer sp, int seconds) {
        relieve(data(sp), sp.level().getGameTime(), seconds, true);
        ModNetwork.sync(sp);
    }

    public static boolean inWithdrawal(Player p) {
        NicotineData d = data(p);
        long now = p.level().getGameTime();
        if (d.stage <= 0 || d.lastDose < 0) return false;
        boolean due = now - d.lastDose > NicotineData.WITHDRAWAL_DELAY_DAYS[d.stage] * DAY;
        return due && !(d.relieved(now) && !d.reliefPartial);
    }

    // ------------------------------------------------------------------ tick

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0 || sp.isSpectator()) return;
        NicotineData d = data(sp);
        ServerLevel level = sp.serverLevel();
        long now = level.getGameTime();

        // gauge; a patch releases +2 nicotine per minute while it lasts
        if (d.relieved(now) && !d.reliefPartial) d.setNicotine(d.nicotine + 2f / 60f);
        if (d.nicotine > 0) d.setNicotine(d.nicotine - 1f / TobaccoConfig.NICOTINE_DECAY_SECONDS.getAsInt());
        if (d.nicotine > NAUSEA_THRESHOLD) {
            sp.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, true, false, true));
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false, true));
        }
        // tolerance: -5 per day without a dose
        if (d.tolerance > 0 && (d.lastDose < 0 || now - d.lastDose > DAY / 4)) d.setTolerance(d.tolerance - 5f / (DAY / 20f));

        if (addiction() && d.stage > 0) tickDependency(sp, d, now);
        if (health()) tickLungs(sp, d, now, level);
        passiveSmoke(sp, d);

        ModNetwork.sync(sp);
    }

    private static void tickDependency(ServerPlayer sp, NicotineData d, long now) {
        boolean withdrawal = inWithdrawal(sp);
        if (withdrawal) {
            int amp = d.stage - 1;
            if (d.relieved(now) && d.reliefPartial) amp = Math.max(0, amp - 1);
            sp.addEffect(new MobEffectInstance(ModEffects.WITHDRAWAL, 60, amp, true, false, true));
            if (d.stage >= 2) sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, d.stage >= 4 ? 1 : 0, true, false, true));
            if (d.stage >= 3) sp.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, d.stage >= 4 ? 1 : 0, true, false, true));
            if (d.stage >= 4 && sp.getRandom().nextInt(120) == 0) sp.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            tickCravings(sp, d, now);
        }

        // quitting counter: real time without a dose
        if (d.lastDose >= 0 && now - d.lastDose >= 20) {
            d.cleanTicks += d.aidUsed ? 16 : 20; // aids slow the descent by 25%
            long needed = NicotineData.QUIT_DAYS[d.stage] * DAY;
            if (d.cleanTicks >= needed) stageDown(sp, d);
        }
        if (d.maxStage >= 2 && d.lastDose >= 0 && now - d.lastDose >= 7 * DAY) ModTriggers.fire(sp, "week_without");
    }

    private static void tickCravings(ServerPlayer sp, NicotineData d, long now) {
        if (d.craving(now)) return;
        if (d.cravingUntil > 0 && d.cravingUntil <= now) {
            // the craving passed without a dose
            d.cravingUntil = -1;
            d.cravingsResisted++;
            if (d.cravingsResisted % 10 == 0) {
                d.cleanTicks += DAY;
                sp.displayClientMessage(Component.translatable("message.tobacco.craving_resisted"), true);
            }
        }
        if (d.nextCraving < 0) d.nextCraving = now + 6000;
        if (now >= d.nextCraving) {
            d.cravingUntil = now + 2400;
            boolean drunk = sp.getData(ModAttachments.ALCOHOL).bac() >= 40;
            d.nextCraving = now + (drunk ? 3000 : 6000); // cravings come twice as often when drunk
            sp.displayClientMessage(Component.translatable("message.tobacco.craving"), true);
        }
    }

    private static void stageDown(ServerPlayer sp, NicotineData d) {
        int from = d.stage;
        d.stage = from - 1;
        d.cleanTicks = 0;
        d.aidUsed = false;
        d.cumulative = d.stage == 0 ? 0 : NicotineData.STAGE_THRESHOLDS[d.stage - 1];
        sp.displayClientMessage(Component.translatable("message.tobacco.stage_down", Component.translatable("stage.tobacco." + d.stage)), false);
        if (d.stage == 0 && d.maxStage >= 4 && !d.newLungs) {
            d.newLungs = true;
            ModTriggers.fire(sp, "free");
        }
    }

    private static void tickLungs(ServerPlayer sp, NicotineData d, long now, ServerLevel level) {
        // +2 per day without smoking
        if (d.lungHealth < 100) {
            if (d.lastLungRegen < 0) d.lastLungRegen = now;
            if (now - d.lastLungRegen >= DAY) {
                d.setLungHealth(d.lungHealth + 2f);
                d.lastLungRegen = now;
            }
        }
        int tier = d.lungTier();
        applyHeartPenalty(sp, LUNG_HEALTH_MOD, tier >= 4 ? -8 : tier >= 3 ? -4 : 0);

        // coughing
        int chance = switch (tier) {
            case 1 -> 240;
            case 2 -> 60;
            case 3, 4 -> 45;
            default -> 0;
        };
        if (chance > 0 && sp.getRandom().nextInt(chance) == 0) cough(sp, d, tier >= 3 ? 2 : tier >= 2 ? 1 : 0);

        // sprinting drains hunger 1.5x faster from tier 2
        if (tier >= 2 && sp.isSprinting()) sp.causeFoodExhaustion(0.28f);

        // short breath below 40: sprint limited to 6 s
        if (tier >= 3) {
            sp.addEffect(new MobEffectInstance(ModEffects.SHORT_BREATH, 60, 0, true, false, true));
            if (d.sprintCooldown > 0) {
                d.sprintCooldown--;
                sp.setSprinting(false);
            } else if (sp.isSprinting()) {
                if (++d.sprintSeconds > 6) {
                    sp.setSprinting(false);
                    d.sprintSeconds = 0;
                    d.sprintCooldown = 4;
                }
            } else {
                d.sprintSeconds = 0;
            }
        }

        // "Poumons de charbon": survive a night below 20
        long time = level.getDayTime() % DAY;
        boolean night = time >= 13000 && time < 23000;
        if (night && d.lungHealth < 20) d.lowLungsAtNight = true;
        if (!night && d.lowLungsAtNight) {
            d.lowLungsAtNight = false;
            if (d.lungHealth < 20) ModTriggers.fire(sp, "coal_lungs");
        }
    }

    /** Max health penalty with a stable modifier id (lungs and liver use different ids). */
    public static void applyHeartPenalty(ServerPlayer sp, ResourceLocation id, double amount) {
        AttributeInstance attr = sp.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;
        AttributeModifier current = attr.getModifier(id);
        if (amount == 0) {
            if (current != null) attr.removeModifier(id);
            return;
        }
        if (current == null || current.amount() != amount) {
            attr.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
            if (sp.getHealth() > sp.getMaxHealth()) sp.setHealth(sp.getMaxHealth());
        }
    }

    /** Cough: noisy, reveals the position, monsters within 16 blocks notice (even sneaking). Fits interrupt bows and meals. */
    public static void cough(ServerPlayer sp, NicotineData d, int intensity) {
        ServerLevel level = sp.serverLevel();
        level.playSound(null, sp.blockPosition(), ModSounds.cough(intensity).value(), SoundSource.PLAYERS, 1.0f + intensity * 0.3f, 0.95f + sp.getRandom().nextFloat() * 0.1f);
        level.gameEvent(sp, net.minecraft.world.level.gameevent.GameEvent.ENTITY_ACTION, sp.position());
        sp.addEffect(new MobEffectInstance(ModEffects.COUGH, 60, intensity, true, false, true));
        ModTriggers.fire(sp, "first_cough");
        if (intensity >= 1) {
            for (Monster m : level.getEntitiesOfClass(Monster.class, new AABB(sp.blockPosition()).inflate(16))) {
                if (m.getTarget() == null && !sp.isCreative()) m.setTarget(sp);
            }
        }
        if (intensity >= 2 && d.lungTier() >= 4 && sp.isUsingItem()) sp.stopUsingItem();
    }

    private static void passiveSmoke(ServerPlayer sp, NicotineData d) {
        if (!TobaccoConfig.PASSIVE_SMOKE.getAsBoolean() || sp.tickCount % 200 != 0) return;
        for (Player other : sp.level().getEntitiesOfClass(Player.class, sp.getBoundingBox().inflate(3), o -> o != sp)) {
            ItemStack using = other.getUseItem();
            boolean smoking = other.isUsingItem() && (using.getItem() instanceof ProductItem pi && pi.kind().smoked
                    || using.getItem() instanceof VapeItem || using.getItem() instanceof ch.rere232.tobacco.item.PipeItem);
            if (smoking) {
                d.setNicotine(d.nicotine + 1);
                break;
            }
        }
    }

    // ------------------------------------------------------------------ events

    /** Air: -20% (tier 1), -50% (tier 3+); "Poumons neufs" +10%. */
    @SubscribeEvent
    public static void onBreathe(LivingBreatheEvent event) {
        if (!(event.getEntity() instanceof Player p) || event.canBreathe() || p.level().isClientSide) return;
        NicotineData d = data(p);
        int tier = health() ? d.lungTier() : 0;
        var r = p.getRandom();
        int consume = event.getConsumeAirAmount();
        if (tier >= 3) consume *= 2;
        else if (tier >= 1 && r.nextInt(4) == 0) consume += 1;
        if (d.newLungs && r.nextInt(10) == 0) consume = 0;
        event.setConsumeAirAmount(consume);
    }

    /** Natural regeneration slowed below 20 lung health. */
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player p && !p.level().isClientSide && health() && data(p).lungTier() >= 4
                && !p.hasEffect(MobEffects.REGENERATION)) {
            event.setAmount(event.getAmount() * 0.5f);
        }
    }

    /** Stage 4 in withdrawal: no sleep without a dose. */
    @SubscribeEvent
    public static void onSleep(CanPlayerSleepEvent event) {
        Player p = event.getEntity();
        if (addiction() && data(p).stage == 4 && inWithdrawal(p) && event.getProblem() == null) {
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
            p.displayClientMessage(Component.translatable("message.tobacco.cant_sleep"), true);
        }
    }

    /** Sleeping during the quit counts double for lung recovery that night. */
    @SubscribeEvent
    public static void onWake(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.wakeImmediately()) return;
        NicotineData d = data(sp);
        long now = sp.level().getGameTime();
        if (health() && (d.lastSmoke < 0 || now - d.lastSmoke > DAY / 2)) d.setLungHealth(d.lungHealth + 2f);
    }

    /** Milk clears current nicotine and bonuses, not dependency nor tolerance. */
    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer sp && event.getItem().is(net.minecraft.world.item.Items.MILK_BUCKET)) {
            data(sp).setNicotine(0);
            if (TobaccoConfig.MILK_CLEARS_ALCOHOL.getAsBoolean()) {
                AlcoholData a = sp.getData(ModAttachments.ALCOHOL);
                a.setBac(0);
            }
            ModNetwork.sync(sp);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            data(event.getEntity()).setNicotine(0);
            event.getEntity().getData(ModAttachments.ALCOHOL).setBac(0);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) ModNetwork.sync(p);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) ModNetwork.sync(p);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) ModNetwork.sync(p);
    }
}
