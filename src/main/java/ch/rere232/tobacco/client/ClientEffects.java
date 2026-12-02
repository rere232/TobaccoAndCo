package ch.rere232.tobacco.client;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.nicotine.ClientNicotine;
import ch.rere232.tobacco.registry.ModEffects;
import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Client-side feelings (sections 5 and 15): drunk camera sway, withdrawal tremor, stumbling, phantom night sounds,
 * absinthe hallucinations. Intensity follows {@code drunk_camera_intensity} (0 turns it off).
 */
public final class ClientEffects {
    private ClientEffects() {}

    private static final SoundEvent[] PHANTOMS = {SoundEvents.ZOMBIE_AMBIENT, SoundEvents.SKELETON_AMBIENT, SoundEvents.CREEPER_PRIMED,
            SoundEvents.SPIDER_AMBIENT, SoundEvents.ENDERMAN_AMBIENT};

    private static float sway(LocalPlayer p) {
        float s = 0;
        int drunk = ModEffects.level(p, ModEffects.DRUNKENNESS);
        if (drunk >= 0) s += 1.5f + drunk * 1.5f;
        return s;
    }

    private static float tremor(LocalPlayer p) {
        float t = 0;
        int w = ModEffects.level(p, ModEffects.WITHDRAWAL);
        if (w >= 1) t += 0.4f * w;
        int a = ModEffects.level(p, ModEffects.ALCOHOL_WITHDRAWAL);
        if (a >= 0) t += 0.4f * (a + 1);
        return t;
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        float intensity = TobaccoConfig.DRUNK_CAMERA_INTENSITY.get().floatValue();
        if (intensity <= 0) return;
        float time = p.tickCount + (float) event.getPartialTick();
        float sway = sway(p) * intensity;
        if (sway > 0) {
            event.setRoll(event.getRoll() + Mth.sin(time * 0.05f) * sway);
            event.setYaw(event.getYaw() + Mth.sin(time * 0.031f) * sway * 0.6f);
            event.setPitch(event.getPitch() + Mth.cos(time * 0.043f) * sway * 0.4f);
        }
        float tremor = tremor(p) * intensity;
        if (tremor > 0) {
            event.setYaw(event.getYaw() + Mth.sin(time * 2.3f) * tremor);
            event.setPitch(event.getPitch() + Mth.cos(time * 2.9f) * tremor);
        }
    }

    /** Very drunk: the walk drifts; boats and mounts steer badly. */
    @SubscribeEvent
    public static void onInput(MovementInputUpdateEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        int drunk = ModEffects.level(p, ModEffects.DRUNKENNESS);
        if (drunk < 1) return;
        float t = p.tickCount * 0.04f;
        float drift = Mth.sin(t) * 0.35f * drunk;
        var input = event.getInput();
        if (input.forwardImpulse != 0 || p.isPassenger()) input.leftImpulse = Mth.clamp(input.leftImpulse + drift, -1, 1);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.isPaused()) return;
        var r = p.getRandom();
        // alcohol withdrawal stage 4: imaginary mobs at night
        long time = mc.level.getDayTime() % 24000;
        if (ClientNicotine.alcoholWithdrawal() && ClientNicotine.alcoholStage() >= 4 && time > 13000 && time < 23000 && r.nextInt(900) == 0) {
            mc.level.playLocalSound(p.getX() + r.nextGaussian() * 6, p.getY(), p.getZ() + r.nextGaussian() * 6,
                    PHANTOMS[r.nextInt(PHANTOMS.length)], SoundSource.HOSTILE, 0.8f, 1f, false);
        }
        // absinthe: light hallucinations
        if (p.hasEffect(ModEffects.HALLUCINATION) && r.nextInt(6) == 0 && !TobaccoConfig.REDUCED_PARTICLES.getAsBoolean()) {
            mc.level.addParticle(r.nextBoolean() ? ParticleTypes.GLOW : ParticleTypes.END_ROD,
                    p.getX() + r.nextGaussian() * 3, p.getEyeY() + r.nextGaussian(), p.getZ() + r.nextGaussian() * 3, 0, 0.01, 0);
        }
    }

    static boolean hasMagnifier() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.getInventory().contains(new net.minecraft.world.item.ItemStack(ModItems.MAGNIFIER.get()));
    }
}
