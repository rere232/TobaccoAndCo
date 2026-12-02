package ch.rere232.tobacco.world;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import ch.rere232.tobacco.registry.ModEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.enchanting.EnchantmentLevelSetEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Behaviour of the mod effects (sections 5 and 15). */
public final class EffectEvents {
    private EffectEvents() {}

    private static final Map<UUID, BlockPos> GLOW_LIGHTS = new HashMap<>();

    /** Concentration I-III: +10/20/30% experience. */
    @SubscribeEvent
    public static void onXp(PlayerXpEvent.XpChange event) {
        int lvl = ModEffects.level(event.getEntity(), ModEffects.CONCENTRATION);
        if (lvl >= 0 && event.getAmount() > 0) {
            event.setAmount(Math.round(event.getAmount() * (1f + 0.1f * (lvl + 1))));
        }
    }

    /** Concentration III: the enchanting table offers one more level. */
    @SubscribeEvent
    public static void onEnchantLevel(EnchantmentLevelSetEvent event) {
        Player p = event.getLevel().getNearestPlayer(event.getPos().getX() + 0.5, event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, 6, false);
        if (p != null && ModEffects.level(p, ModEffects.CONCENTRATION) >= 2 && event.getEnchantLevel() > 0) {
            event.setEnchantLevel(event.getEnchantLevel() + 1);
        }
    }

    /** Calm: bees, wolves and piglins do not turn hostile. */
    @SubscribeEvent
    public static void onTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget();
        if (target instanceof Player p && p.hasEffect(ModEffects.CALM)) {
            Entity mob = event.getEntity();
            if (mob instanceof Bee || mob instanceof Wolf || mob instanceof AbstractPiglin) event.setCanceled(true);
        }
    }

    /** Calm I-II: monsters detect the player from 15/30% less far. Cough cancels stealth. */
    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (!(event.getEntity() instanceof Player p) || !(event.getLookingEntity() instanceof Enemy)) return;
        int calm = ModEffects.level(p, ModEffects.CALM);
        if (calm >= 0) event.modifyVisibility(calm >= 1 ? 0.7 : 0.85);
        if (p.hasEffect(ModEffects.COUGH)) event.modifyVisibility(2.0);
    }

    /** Clarity: immune to Nausea, Blindness and Darkness (Warden). */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity e = event.getEntity();
        if (!e.hasEffect(ModEffects.CLARITY)) return;
        var effect = event.getEffectInstance().getEffect();
        if (effect.is(MobEffects.CONFUSION) || effect.is(MobEffects.BLINDNESS) || effect.is(MobEffects.DARKNESS)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEffectInstance().getEffect().is(ModEffects.CLARITY)) {
            LivingEntity e = event.getEntity();
            e.removeEffect(MobEffects.CONFUSION);
            e.removeEffect(MobEffects.BLINDNESS);
            e.removeEffect(MobEffects.DARKNESS);
        }
    }

    /** Drunk or in deep withdrawal: arrows fly off target. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof Player p)) return;
        int shake = 0;
        if (p.hasEffect(ModEffects.DRUNKENNESS)) shake += 1 + ModEffects.level(p, ModEffects.DRUNKENNESS);
        if (ModEffects.level(p, ModEffects.WITHDRAWAL) >= 2) shake += 1;
        if (p.hasEffect(ModEffects.ALCOHOL_WITHDRAWAL)) shake += 1;
        if (p.hasEffect(ModEffects.COUGH)) shake += 1;
        if (shake == 0) return;
        var r = p.getRandom();
        double s = 0.04 * shake;
        Vec3 v = arrow.getDeltaMovement();
        arrow.setDeltaMovement(v.add((r.nextDouble() - 0.5) * s * v.length(), (r.nextDouble() - 0.5) * s * v.length(), (r.nextDouble() - 0.5) * s * v.length()));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        // Warmth: no freezing in powder snow or cold biomes
        if (sp.hasEffect(ModEffects.WARMTH) && sp.getTicksFrozen() > 0) sp.setTicksFrozen(0);
        if (sp.tickCount % 10 == 0) glow(sp);
        if (sp.tickCount % 100 == 0) shareSaturation(sp);
    }

    /** Glow: the player emits light 8, with invisible light blocks that follow them. */
    private static void glow(ServerPlayer sp) {
        ServerLevel level = sp.serverLevel();
        BlockPos old = GLOW_LIGHTS.get(sp.getUUID());
        boolean glowing = sp.hasEffect(ModEffects.GLOW) && !sp.isSpectator();
        BlockPos target = glowing ? sp.blockPosition().above() : null;
        if (old != null && !old.equals(target) && level.getBlockState(old).is(Blocks.LIGHT)) {
            level.setBlock(old, level.getFluidState(old).isSource() ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            GLOW_LIGHTS.remove(sp.getUUID());
        }
        if (target != null && level.isEmptyBlock(target)) {
            level.setBlock(target, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 8), 3);
            GLOW_LIGHTS.put(sp.getUUID(), target);
        }
    }

    /** Conviviality in multiplayer: nearby convivial players share their saturation. */
    private static void shareSaturation(ServerPlayer sp) {
        if (!sp.hasEffect(ModEffects.CONVIVIALITY)) return;
        for (Player other : sp.level().getEntitiesOfClass(Player.class, sp.getBoundingBox().inflate(6), o -> o != sp && o.hasEffect(ModEffects.CONVIVIALITY))) {
            float a = sp.getFoodData().getSaturationLevel();
            float b = other.getFoodData().getSaturationLevel();
            if (a - b > 1) {
                sp.getFoodData().setSaturation(a - 0.5f);
                other.getFoodData().setSaturation(Math.min(other.getFoodData().getFoodLevel(), b + 0.5f));
            }
        }
    }
}
