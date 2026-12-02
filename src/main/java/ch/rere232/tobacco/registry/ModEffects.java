package ch.rere232.tobacco.registry;

import ch.rere232.tobacco.TobaccoMod;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Mod effects (sections 5 and 15). Most behaviours live in event handlers
 * ({@code EffectEvents}); attribute-based parts are declared here.
 */
public final class ModEffects {
    private ModEffects() {}

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, TobaccoMod.MODID);

    static class Simple extends MobEffect {
        Simple(MobEffectCategory category, int color) {
            super(category, color);
        }
    }

    /** Courage: 2 / 4 absorption hearts, -30% knockback. */
    static class Courage extends MobEffect {
        Courage() {
            super(MobEffectCategory.BENEFICIAL, 0xD9822B);
            addAttributeModifier(Attributes.MAX_ABSORPTION, TobaccoMod.id("effect.courage_absorption"), 4.0, AttributeModifier.Operation.ADD_VALUE);
            addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, TobaccoMod.id("effect.courage_knockback"), 0.3, AttributeModifier.Operation.ADD_VALUE);
        }

        @Override
        public void onEffectStarted(LivingEntity entity, int amplifier) {
            super.onEffectStarted(entity, amplifier);
            entity.setAbsorptionAmount(Math.max(entity.getAbsorptionAmount(), 4.0f * (amplifier + 1)));
        }
    }

    // Tobacco
    public static final DeferredHolder<MobEffect, MobEffect> CONCENTRATION = EFFECTS.register("concentration", () -> new Simple(MobEffectCategory.BENEFICIAL, 0x7FB3D5));
    public static final DeferredHolder<MobEffect, MobEffect> CALM = EFFECTS.register("calm", () -> new Simple(MobEffectCategory.BENEFICIAL, 0xA3C99A));
    public static final DeferredHolder<MobEffect, MobEffect> CLARITY = EFFECTS.register("clarity", () -> new Simple(MobEffectCategory.BENEFICIAL, 0xE8F4F8));
    public static final DeferredHolder<MobEffect, MobEffect> COUGH = EFFECTS.register("cough", () -> new Simple(MobEffectCategory.HARMFUL, 0x8C8C8C));
    public static final DeferredHolder<MobEffect, MobEffect> SHORT_BREATH = EFFECTS.register("short_breath", () -> new Simple(MobEffectCategory.HARMFUL, 0x6E7B8B));
    public static final DeferredHolder<MobEffect, MobEffect> BAD_BREATH = EFFECTS.register("bad_breath", () -> new Simple(MobEffectCategory.HARMFUL, 0x9C8B3E));
    public static final DeferredHolder<MobEffect, MobEffect> WITHDRAWAL = EFFECTS.register("withdrawal", () -> new Simple(MobEffectCategory.HARMFUL, 0x5A5A5A)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, TobaccoMod.id("effect.withdrawal_mining"), -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    // Alcohol
    public static final DeferredHolder<MobEffect, MobEffect> WARMTH = EFFECTS.register("warmth", () -> new Simple(MobEffectCategory.BENEFICIAL, 0xE2683C));
    public static final DeferredHolder<MobEffect, MobEffect> COURAGE = EFFECTS.register("courage", Courage::new);
    public static final DeferredHolder<MobEffect, MobEffect> CONVIVIALITY = EFFECTS.register("conviviality", () -> new Simple(MobEffectCategory.BENEFICIAL, 0xE6B85C));
    public static final DeferredHolder<MobEffect, MobEffect> GLOW = EFFECTS.register("glow", () -> new Simple(MobEffectCategory.BENEFICIAL, 0xF5D26B));
    public static final DeferredHolder<MobEffect, MobEffect> DRUNKENNESS = EFFECTS.register("drunkenness", () -> new Simple(MobEffectCategory.HARMFUL, 0x8E3F6B));
    public static final DeferredHolder<MobEffect, MobEffect> HANGOVER = EFFECTS.register("hangover", () -> new Simple(MobEffectCategory.HARMFUL, 0x7A7F4A)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, TobaccoMod.id("effect.hangover_mining"), -0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.ATTACK_DAMAGE, TobaccoMod.id("effect.hangover_attack"), -2.0, AttributeModifier.Operation.ADD_VALUE));
    public static final DeferredHolder<MobEffect, MobEffect> ALCOHOL_WITHDRAWAL = EFFECTS.register("alcohol_withdrawal", () -> new Simple(MobEffectCategory.HARMFUL, 0x4A3F5A));
    /** Absinthe: light visual hallucinations (client). */
    public static final DeferredHolder<MobEffect, MobEffect> HALLUCINATION = EFFECTS.register("hallucination", () -> new Simple(MobEffectCategory.NEUTRAL, 0x9CCB3A));
    /** Cigar + whisky or rum (section 15). */
    public static final DeferredHolder<MobEffect, MobEffect> GENTLEMAN = EFFECTS.register("gentleman", () -> new Simple(MobEffectCategory.BENEFICIAL, 0x6B4423));
    /** Permanent bonuses earned by quitting ("Poumons neufs", "Foie d'acier") are shown as long effects re-applied on login. */
    public static final DeferredHolder<MobEffect, MobEffect> NEW_LUNGS = EFFECTS.register("new_lungs", () -> new Simple(MobEffectCategory.BENEFICIAL, 0xBFE3F0));
    public static final DeferredHolder<MobEffect, MobEffect> STEEL_LIVER = EFFECTS.register("steel_liver", () -> new Simple(MobEffectCategory.BENEFICIAL, 0xB0B7BF));

    public static boolean has(LivingEntity e, Holder<MobEffect> effect) {
        return e.hasEffect(effect);
    }

    public static int level(LivingEntity e, Holder<MobEffect> effect) {
        var inst = e.getEffect(effect);
        return inst == null ? -1 : inst.getAmplifier();
    }
}
