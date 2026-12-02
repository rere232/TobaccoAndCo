package ch.rere232.tobacco.client;

import net.minecraft.client.gui.GuiGraphics;

/** Vanilla-looking panels and slots drawn with fills (no texture needed per machine). */
final class Gui {
    private Gui() {}

    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
        g.fill(x + 1, y, x + w - 1, y + 2, 0xFFFFFFFF);
        g.fill(x, y + 1, x + 2, y + h - 1, 0xFFFFFFFF);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h, 0xFF555555);
        g.fill(x + w - 2, y + 1, x + w, y + h - 1, 0xFF555555);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFC6C6C6);
    }

    static void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
        g.fill(x - 1, y - 1, x + 17, y, 0xFF373737);
        g.fill(x - 1, y - 1, x, y + 17, 0xFF373737);
        g.fill(x - 1, y + 16, x + 17, y + 17, 0xFFFFFFFF);
        g.fill(x + 16, y - 1, x + 17, y + 17, 0xFFFFFFFF);
    }

    static void bigSlot(GuiGraphics g, int x, int y) {
        g.fill(x - 5, y - 5, x + 21, y + 21, 0xFF8B8B8B);
        g.fill(x - 5, y - 5, x + 21, y - 4, 0xFF373737);
        g.fill(x - 5, y - 5, x - 4, y + 21, 0xFF373737);
        g.fill(x - 5, y + 20, x + 21, y + 21, 0xFFFFFFFF);
        g.fill(x + 20, y - 5, x + 21, y + 21, 0xFFFFFFFF);
    }

    /** Vertical gauge filling from the bottom. */
    static void bar(GuiGraphics g, int x, int y, int w, int h, float fill, int color) {
        g.fill(x, y, x + w, y + h, 0xFF373737);
        int filled = Math.round((h - 2) * Math.clamp(fill, 0f, 1f));
        g.fill(x + 1, y + h - 1 - filled, x + w - 1, y + h - 1, color);
    }

    /** Progress arrow pointing right. */
    static void arrow(GuiGraphics g, int x, int y, float progress) {
        int w = 22;
        g.fill(x, y + 5, x + 15, y + 10, 0xFF8B8B8B);
        for (int i = 0; i < 7; i++) g.fill(x + 15 + i, y + i, x + 16 + i, y + 15 - i, 0xFF8B8B8B);
        int px = Math.round(w * Math.clamp(progress, 0f, 1f));
        for (int col = 0; col < px; col++) {
            int top = col < 15 ? 5 : col - 15;
            int bottom = col < 15 ? 10 : 15 - (col - 15);
            g.fill(x + col, y + top, x + col + 1, y + bottom, 0xFFFFFFFF);
        }
    }
}
