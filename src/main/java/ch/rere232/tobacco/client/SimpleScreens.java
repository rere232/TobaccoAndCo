package ch.rere232.tobacco.client;

import ch.rere232.tobacco.item.CaseItem;
import ch.rere232.tobacco.menu.StationMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Workstation and case screens. */
public final class SimpleScreens {
    private SimpleScreens() {}

    /** Manual workstations: 2x3 ingredient grid, arrow, result. */
    public static class Station extends AbstractContainerScreen<StationMenu> {
        /** Arrow between the grid and the result, relative to the screen. */
        public static final Rect2i ARROW = new Rect2i(92, 35, 24, 17);
        private final GuiTheme theme;

        Station(StationMenu menu, Inventory inv, Component title) {
            super(menu, inv, title);
            this.theme = GuiTheme.of(menu.station);
        }

        public String station() {
            return menu.station;
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.render(g, mouseX, mouseY, partialTick);
            renderTooltip(g, mouseX, mouseY);
        }

        @Override
        protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
            int x = leftPos, y = topPos;
            Gui.panel(g, theme, x, y, imageWidth, imageHeight);
            Gui.inset(g, theme, x + 22, y + 16, 132, 55);
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot s = menu.slots.get(i);
                if (i == StationMenu.RESULT) Gui.bigSlot(g, theme, x + s.x, y + s.y);
                else Gui.slot(g, theme, x + s.x, y + s.y);
            }
            boolean ready = menu.slots.get(StationMenu.RESULT).hasItem();
            Gui.arrow(g, theme, x + ARROW.getX(), y + ARROW.getY(), ready ? 1f : 0f);
        }

        @Override
        protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
            g.drawString(font, title, titleLabelX, titleLabelY, theme.title, false);
            g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, theme.text, false);
        }
    }

    /** Cigarette / cigar cases, snuff and snus boxes. */
    public static class Case extends AbstractContainerScreen<CaseItem.Menu> {
        private final GuiTheme theme = GuiTheme.of("case");

        Case(CaseItem.Menu menu, Inventory inv, Component title) {
            super(menu, inv, title);
            this.imageHeight = menu.inventoryY() + 82;
            this.inventoryLabelY = menu.inventoryY() - 11;
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.render(g, mouseX, mouseY, partialTick);
            renderTooltip(g, mouseX, mouseY);
        }

        @Override
        protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
            Gui.panel(g, theme, leftPos, topPos, imageWidth, imageHeight);
            for (Slot s : menu.slots) Gui.slot(g, theme, leftPos + s.x, topPos + s.y);
        }

        @Override
        protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
            g.drawString(font, title, titleLabelX, titleLabelY, theme.title, false);
            g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, theme.text, false);
        }
    }
}
