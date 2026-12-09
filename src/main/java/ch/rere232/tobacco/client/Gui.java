package ch.rere232.tobacco.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Themed drawing helpers: panels, insets and gauges are nine-sliced GUI sprites, fills are tiled. */
final class Gui {
    private Gui() {}

    static void panel(GuiGraphics g, GuiTheme t, int x, int y, int w, int h) {
        g.blitSprite(t.sprite("panel"), x, y, w, h);
    }

    /** Sunken area grouping the working part of a screen. */
    static void inset(GuiGraphics g, GuiTheme t, int x, int y, int w, int h) {
        g.blitSprite(t.sprite("inset"), x, y, w, h);
    }

    /** Slot frame around the 16x16 item area at (x, y). */
    static void slot(GuiGraphics g, GuiTheme t, int x, int y) {
        g.blitSprite(t.sprite("slot"), x - 1, y - 1, 18, 18);
    }

    /** Large result slot around the 16x16 item area at (x, y). */
    static void bigSlot(GuiGraphics g, GuiTheme t, int x, int y) {
        g.blitSprite(t.sprite("slot_large"), x - 5, y - 5, 26, 26);
    }

    /** Progress arrow (24x17) pointing right. */
    static void arrow(GuiGraphics g, GuiTheme t, int x, int y, float progress) {
        g.blitSprite(t.sprite("arrow"), x, y, 24, 17);
        int w = Math.round(24 * Math.clamp(progress, 0f, 1f));
        if (w > 0) g.blitSprite(t.sprite("arrow_full"), 24, 17, 0, 0, x, y, w, 17);
    }

    /** Vertical gauge filling from the bottom; (x, y, w, h) is the outer frame. */
    static void gauge(GuiGraphics g, GuiTheme t, int x, int y, int w, int h, float fill, String fillSprite) {
        g.blitSprite(t.sprite("gauge"), x, y, w, h);
        int inner = h - 4;
        int filled = Math.round(inner * Math.clamp(fill, 0f, 1f));
        if (filled > 0) g.blitSprite(GuiTheme.common(fillSprite), x + 2, y + 2 + inner - filled, w - 4, filled);
        // scale marks
        for (int i = 1; i < 4; i++) {
            int my = y + 2 + inner * i / 4;
            g.fill(x + w - 4, my, x + w - 2, my + 1, 0x66000000);
        }
    }

    /** Horizontal gauge filling from the left. */
    static void hGauge(GuiGraphics g, GuiTheme t, int x, int y, int w, int h, float fill, String fillSprite) {
        g.blitSprite(t.sprite("gauge"), x, y, w, h);
        int inner = w - 4;
        int filled = Math.round(inner * Math.clamp(fill, 0f, 1f));
        if (filled > 0) g.blitSprite(GuiTheme.common(fillSprite), x + 2, y + 2, filled, h - 4);
    }

    /** Burn indicator (14x14), lit from the bottom. */
    static void flame(GuiGraphics g, int x, int y, float fill) {
        g.blitSprite(GuiTheme.common("flame"), x, y, 14, 14);
        int h = Math.round(14 * Math.clamp(fill, 0f, 1f));
        if (h > 0) g.blitSprite(GuiTheme.common("flame_full"), 14, 14, 0, 14 - h, x, y + 14 - h, 14, h);
    }

    static void label(GuiGraphics g, Font font, GuiTheme t, Component text, int x, int y) {
        g.drawString(font, text, x, y, t.text, false);
    }

    static void centered(GuiGraphics g, Font font, GuiTheme t, Component text, int cx, int y) {
        g.drawString(font, text, cx - font.width(text) / 2, y, t.text, false);
    }

    static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
