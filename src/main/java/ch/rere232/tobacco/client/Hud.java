package ch.rere232.tobacco.client;

import ch.rere232.tobacco.TobaccoConfig;
import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.nicotine.ClientNicotine;
import ch.rere232.tobacco.nicotine.NicotineSystem;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** HUD layers (section 11): nicotine gauge + dependency icon, alcohol gauge, withdrawal vignette, coma blackout. */
final class Hud {
    private Hud() {}

    private static final ResourceLocation ICONS = TobaccoMod.id("textures/gui/nicotine_icons.png");
    private static final int TEX_W = 126;
    private static final int TEX_H = 9;

    private static boolean visible(Minecraft mc) {
        return !mc.options.hideGui && mc.player != null && mc.gameMode != null && mc.gameMode.canHurtPlayer();
    }

    /** Nicotine: 10 leaves (10 points each), red above the nausea threshold, plus the dependency stage icon. */
    static final LayeredDraw.Layer NICOTINE = (GuiGraphics g, DeltaTracker delta) -> {
        Minecraft mc = Minecraft.getInstance();
        if (!visible(mc)) return;
        TobaccoConfig.HudPosition pos = TobaccoConfig.HUD_POSITION.get();
        float nicotine = ClientNicotine.nicotine();
        int stage = ClientNicotine.stage();
        if (pos == TobaccoConfig.HudPosition.HIDDEN || (nicotine <= 0.05f && stage == 0)) return;
        boolean right = pos == TobaccoConfig.HudPosition.HOTBAR_RIGHT;
        int width = g.guiWidth();
        int y = g.guiHeight() - (right ? mc.gui.rightHeight : mc.gui.leftHeight);
        boolean high = nicotine > NicotineSystem.NAUSEA_THRESHOLD;
        boolean pulse = ClientNicotine.craving() && (mc.player.tickCount / 5) % 2 == 0;
        for (int i = 0; i < 10; i++) {
            int x = right ? width / 2 + 91 - i * 8 - 9 : width / 2 - 91 + i * 8;
            float slot = nicotine - i * 10f;
            int u = slot >= 7.5f ? (high ? 27 : 18) : slot >= 2.5f ? 9 : 0;
            g.blit(ICONS, x, y + (pulse && i == 0 ? -1 : 0), u, 0, 9, 9, TEX_W, TEX_H);
        }
        if (stage > 0) {
            int x = right ? width / 2 + 91 - 10 * 8 - 11 : width / 2 - 91 + 10 * 8 + 2;
            g.blit(ICONS, x, y, 36 + (Math.min(stage, 4) - 1) * 9, 0, 9, 9, TEX_W, TEX_H);
        }
        if (right) mc.gui.rightHeight += 10;
        else mc.gui.leftHeight += 10;
    };

    /** Alcohol: 5 bottles (20 points each), only while blood alcohol is above 0. */
    static final LayeredDraw.Layer ALCOHOL = (GuiGraphics g, DeltaTracker delta) -> {
        Minecraft mc = Minecraft.getInstance();
        if (!visible(mc) || TobaccoConfig.HUD_POSITION.get() == TobaccoConfig.HudPosition.HIDDEN) return;
        float bac = ClientNicotine.bac();
        if (bac <= 0.05f) return;
        int width = g.guiWidth();
        int y = g.guiHeight() - mc.gui.leftHeight;
        for (int i = 0; i < 5; i++) {
            int x = width / 2 - 91 + i * 8;
            float slot = bac - i * 20f;
            int u = slot >= 15 ? 90 : slot >= 5 ? 81 : 72;
            if (slot >= 15 && bac >= 80) u = 99;
            g.blit(ICONS, x, y, u, 0, 9, 9, TEX_W, TEX_H);
        }
        mc.gui.leftHeight += 10;
    };

    /** Grey vignette in withdrawal, stronger with the stage. */
    static final LayeredDraw.Layer VIGNETTE = (GuiGraphics g, DeltaTracker delta) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !TobaccoConfig.WITHDRAWAL_VIGNETTE.getAsBoolean()) return;
        int stage = 0;
        if (ClientNicotine.withdrawal()) stage = ClientNicotine.stage();
        if (ClientNicotine.alcoholWithdrawal()) stage = Math.max(stage, ClientNicotine.alcoholStage());
        if (stage <= 0) return;
        int w = g.guiWidth();
        int h = g.guiHeight();
        int depth = 12 + stage * 10;
        int maxAlpha = 40 + stage * 25;
        for (int i = 0; i < depth; i++) {
            int a = maxAlpha * (depth - i) / depth;
            int c = (a << 24) | 0x303030;
            g.fill(0, i, w, i + 1, c);
            g.fill(0, h - i - 1, w, h - i, c);
            g.fill(i, 0, i + 1, h, c);
            g.fill(w - i - 1, 0, w - i, h, c);
        }
    };

    /** Alcohol coma: black screen with a message. */
    static final LayeredDraw.Layer COMA = (GuiGraphics g, DeltaTracker delta) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !ClientNicotine.coma()) return;
        g.fill(0, 0, g.guiWidth(), g.guiHeight(), 0xF0000000);
        g.drawCenteredString(mc.font, Component.translatable("message.tobacco.coma"), g.guiWidth() / 2, g.guiHeight() / 2, 0x888888);
    };
}
