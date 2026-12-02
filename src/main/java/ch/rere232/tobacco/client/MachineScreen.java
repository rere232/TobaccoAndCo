package ch.rere232.tobacco.client;

import java.util.ArrayList;
import java.util.List;

import ch.rere232.tobacco.machine.MachineBlockEntity;
import ch.rere232.tobacco.machine.MachineMenu;
import ch.rere232.tobacco.machine.MachineSpec;
import ch.rere232.tobacco.machine.PotStillBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Screen for every machine: slots, FE and water gauges, progress, redstone and face configuration. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int[] FACE_COLORS = {0xFF555555, 0xFF3B6FD9, 0xFFD98A3B, 0xFF3BA24A};
    private final List<Button> faceButtons = new ArrayList<>();
    private Button redstoneButton;

    public MachineScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageHeight = menu.imageHeight;
        this.inventoryLabelY = menu.inventoryY - 11;
    }

    private MachineSpec spec() {
        return menu.spec;
    }

    private boolean manual() {
        return spec().power() == MachineSpec.Power.MANUAL || spec().power() == MachineSpec.Power.MANUAL_OR_POWER;
    }

    private boolean potStill() {
        return spec().id().equals("pot_still");
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    protected void init() {
        super.init();
        faceButtons.clear();
        boolean sided = spec().inputs() + spec().outputs() > 0 && spec().layout() == MachineSpec.Layout.PROCESS;
        if (spec().usesEnergy() || sided) {
            redstoneButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(MachineBlockEntity.BUTTON_REDSTONE))
                    .bounds(leftPos + imageWidth + 2, topPos + 4, 34, 14).build());
        }
        if (sided) {
            for (Direction d : Direction.values()) {
                int i = d.get3DDataValue();
                Button b = addRenderableWidget(Button.builder(Component.literal(d.getName().substring(0, 1).toUpperCase()),
                        btn -> click(MachineBlockEntity.BUTTON_FACE_BASE + i)).bounds(leftPos + imageWidth + 2, topPos + 22 + i * 15, 34, 14).build());
                faceButtons.add(b);
            }
        }
        if (manual()) {
            addRenderableWidget(Button.builder(Component.translatable("gui.tobacco.crank"), b -> click(MachineBlockEntity.BUTTON_CRANK))
                    .bounds(leftPos + 76, topPos + 56, 34, 16).build());
        }
        if (potStill()) {
            addRenderableWidget(Button.builder(Component.translatable("gui.tobacco.cut_start"), b -> click(PotStillBlockEntity.BUTTON_START))
                    .bounds(leftPos + 62, topPos + 58, 40, 16).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.tobacco.cut_stop"), b -> click(PotStillBlockEntity.BUTTON_STOP))
                    .bounds(leftPos + 104, topPos + 58, 40, 16).build());
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (redstoneButton != null) {
            redstoneButton.setMessage(Component.translatable("gui.tobacco.redstone." + menu.redstone().name().toLowerCase()));
        }
        for (int i = 0; i < faceButtons.size(); i++) {
            MachineBlockEntity.Face f = menu.face(i);
            faceButtons.get(i).setMessage(Component.literal(Direction.from3DDataValue(i).getName().substring(0, 1).toUpperCase()
                    + " " + Component.translatable("gui.tobacco.face." + f.name().toLowerCase()).getString().charAt(0)));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        int x = mouseX - leftPos;
        int y = mouseY - topPos;
        if (menu.maxEnergy() > 0 && x >= 8 && x < 16 && y >= 17 && y < 69) {
            g.renderTooltip(font, Component.translatable("gui.tobacco.energy", menu.energy(), menu.maxEnergy()), mouseX, mouseY);
        }
        if (menu.maxWater() > 0 && x >= 20 && x < 28 && y >= 17 && y < 69) {
            g.renderTooltip(font, Component.translatable("gui.tobacco.water", menu.water(), menu.maxWater()), mouseX, mouseY);
        }
        for (int i = 0; i < faceButtons.size(); i++) {
            if (faceButtons.get(i).isHovered()) {
                g.renderTooltip(font, Component.translatable("gui.tobacco.face_tooltip",
                        Component.translatable("direction.tobacco." + Direction.from3DDataValue(i).getName()),
                        Component.translatable("gui.tobacco.face." + menu.face(i).name().toLowerCase())), mouseX, mouseY);
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        Gui.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot s = menu.slots.get(i);
            Gui.slot(g, leftPos + s.x, topPos + s.y);
        }
        if (menu.maxEnergy() > 0) Gui.bar(g, leftPos + 8, topPos + 17, 8, 52, (float) menu.energy() / menu.maxEnergy(), 0xFFD13B3B);
        if (menu.maxWater() > 0) Gui.bar(g, leftPos + 20, topPos + 17, 8, 52, (float) menu.water() / menu.maxWater(), 0xFF3B6FD9);
        if (spec().layout() == MachineSpec.Layout.PROCESS && spec().outputs() > 0) {
            Gui.arrow(g, leftPos + 82, topPos + 35, menu.progress());
        }
        for (int i = 0; i < faceButtons.size(); i++) {
            Button b = faceButtons.get(i);
            g.fill(b.getX() - 3, b.getY() + 2, b.getX() - 1, b.getY() + 12, FACE_COLORS[menu.face(i).ordinal()]);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        String id = spec().id();
        if (id.equals("combustion_generator")) {
            g.drawString(font, Component.translatable("gui.tobacco.burn", menu.extra(0) / 10), 80, 60, 0x404040, false);
        } else if (id.equals("humidor")) {
            int h = menu.extra(0);
            boolean ok = h >= 60 && h <= 75;
            g.drawString(font, Component.translatable("gui.tobacco.humidity", h).withStyle(ok ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED),
                    100, 6, 0x404040, false);
        } else if (potStill() || id.equals("distillation_column")) {
            int t = menu.extra(0);
            float frac = menu.progress();
            String zone = frac < PotStillBlockEntity.HEADS_END ? "heads" : frac > PotStillBlockEntity.TAILS_START ? "tails" : "heart";
            int color = zone.equals("heart") ? 0x2E8B2E : 0xB03030;
            g.drawString(font, Component.translatable("gui.tobacco.temperature", t), 84, 22, 0x404040, false);
            g.drawString(font, Component.translatable("gui.tobacco.zone." + zone), 66, 48, color, false);
            int state = menu.extra(1);
            if ((state & 4) == 0) {
                String s = (state & 2) != 0 ? "gui.tobacco.cut_done" : (state & 1) != 0 ? "gui.tobacco.cut_collecting" : "gui.tobacco.cut_waiting";
                g.drawString(font, Component.translatable(s), 8, menu.inventoryY - 22, 0x404040, false);
            }
            drawThermometer(g, frac);
        }
        if (manual()) g.drawString(font, Component.translatable("gui.tobacco.crank_hint"), 8, menu.inventoryY - 22, 0x707070, false);
    }

    /** Thermometer scale with the heads / heart / tails zones. */
    private void drawThermometer(GuiGraphics g, float frac) {
        int x0 = 150, y0 = 17, h = 52;
        g.fill(x0, y0, x0 + 8, y0 + h, 0xFF373737);
        int headsY = y0 + h - Math.round(h * PotStillBlockEntity.HEADS_END);
        int tailsY = y0 + h - Math.round(h * PotStillBlockEntity.TAILS_START);
        g.fill(x0 + 1, headsY, x0 + 7, y0 + h - 1, 0xFFB03030);
        g.fill(x0 + 1, tailsY, x0 + 7, headsY, 0xFF2E8B2E);
        g.fill(x0 + 1, y0 + 1, x0 + 7, tailsY, 0xFFB07030);
        int level = y0 + h - Math.round(h * frac);
        g.fill(x0 - 2, level, x0 + 10, level + 1, 0xFFFFFFFF);
    }
}
