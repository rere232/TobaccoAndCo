package ch.rere232.tobacco.client;

import ch.rere232.tobacco.item.CaseItem;
import ch.rere232.tobacco.menu.StationMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Workstation and case screens. */
final class SimpleScreens {
    private SimpleScreens() {}

    static class Station extends AbstractContainerScreen<StationMenu> {
        Station(StationMenu menu, Inventory inv, Component title) {
            super(menu, inv, title);
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.render(g, mouseX, mouseY, partialTick);
            renderTooltip(g, mouseX, mouseY);
        }

        @Override
        protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
            Gui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot s = menu.slots.get(i);
                if (i == StationMenu.RESULT) Gui.bigSlot(g, leftPos + s.x, topPos + s.y);
                else Gui.slot(g, leftPos + s.x, topPos + s.y);
            }
            Gui.arrow(g, leftPos + 90, topPos + 35, 0);
        }
    }

    static class Case extends AbstractContainerScreen<CaseItem.Menu> {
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
            Gui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (Slot s : menu.slots) Gui.slot(g, leftPos + s.x, topPos + s.y);
        }
    }
}
