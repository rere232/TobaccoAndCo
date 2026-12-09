package ch.rere232.tobacco.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import ch.rere232.tobacco.machine.MachineBlockEntity;
import ch.rere232.tobacco.machine.MachineBlockEntity.Face;
import ch.rere232.tobacco.machine.MachineBlockEntity.Status;
import ch.rere232.tobacco.machine.MachineMenu;
import ch.rere232.tobacco.machine.MachineSpec;
import ch.rere232.tobacco.machine.PotStillBlockEntity;
import ch.rere232.tobacco.machine.ServiceBlockEntity;
import ch.rere232.tobacco.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Screen shared by every machine. Wood, steel or copper look depending on the block ({@link GuiTheme}).
 * Left: energy / water gauges. Middle: the work area. Bottom right: status line (hover for a hint).
 * Side panel: redstone control and side configuration laid out as the faces of the block.
 */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int SIDE_W = 66;
    /** Relative sides, in the order of the net: top, left, front, right, bottom, back. */
    private static final String[] SIDE_NAMES = {"top", "left", "front", "right", "bottom", "back"};
    private static final int[][] NET = {{25, 0}, {7, 18}, {25, 18}, {43, 18}, {25, 36}, {43, 36}};

    private final GuiTheme theme;
    private final List<ThemedButton> sideButtons = new ArrayList<>();
    private final int[] sideToFace = new int[6];
    @Nullable private ThemedButton redstoneButton;
    @Nullable private ThemedButton collectButton;
    @Nullable private ThemedButton cutButton;
    @Nullable private ThemedButton crankButton;
    private int sideH;

    public MachineScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.theme = GuiTheme.of(menu.spec.id());
        this.imageHeight = menu.imageHeight;
        this.inventoryLabelY = menu.inventoryY - 11;
    }

    // ------------------------------------------------------------------ shape of the screen

    private MachineSpec spec() {
        return menu.spec;
    }

    private String id() {
        return spec().id();
    }

    private boolean process() {
        return spec().layout() == MachineSpec.Layout.PROCESS;
    }

    private boolean manual() {
        return spec().power() == MachineSpec.Power.MANUAL || spec().power() == MachineSpec.Power.MANUAL_OR_POWER;
    }

    private boolean still() {
        return id().equals("pot_still") || id().equals("distillation_column");
    }

    private boolean sided() {
        return process() && spec().inputs() + spec().outputs() > 0;
    }

    private boolean hasRedstone() {
        return process() && (spec().usesEnergy() || sided());
    }

    /** Storage blocks show their energy in the side panel. */
    private boolean sideEnergy() {
        return !process() && spec().usesEnergy();
    }

    private boolean hasSidePanel() {
        return hasRedstone() || sideEnergy();
    }

    private int upgradeStart() {
        return spec().inputs() + spec().outputs();
    }

    /** Arrow position relative to the screen, or null when the machine has no progress. */
    @Nullable
    public Rect2i arrowArea() {
        if (!process() || spec().outputs() == 0) return null;
        return new Rect2i(82, 35, 24, 17);
    }

    public String machineId() {
        return id();
    }

    /** Areas outside the main panel (for JEI to keep its overlay clear). */
    public List<Rect2i> extraAreas() {
        return hasSidePanel() ? List.of(new Rect2i(leftPos + imageWidth + 2, topPos, SIDE_W, sideH)) : List.of();
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    // ------------------------------------------------------------------ widgets

    @Override
    protected void init() {
        super.init();
        titleLabelX = 8;
        sideButtons.clear();
        redstoneButton = collectButton = cutButton = crankButton = null;
        int sx = leftPos + imageWidth + 2;
        int y = topPos + 16;
        if (hasRedstone()) {
            redstoneButton = addRenderableWidget(new ThemedButton(theme, sx + 23, y, 20, 20, Component.empty(),
                    () -> click(MachineBlockEntity.BUTTON_REDSTONE)));
            y += 26;
        }
        if (sided()) {
            Direction front = menu.facing();
            Direction[] rel = {Direction.UP, front.getClockWise(), front, front.getCounterClockWise(), Direction.DOWN, front.getOpposite()};
            y += 10;
            for (int i = 0; i < 6; i++) {
                int face = rel[i].get3DDataValue();
                sideToFace[i] = face;
                ThemedButton b = new ThemedButton(theme, sx + NET[i][0], y + NET[i][1], 16, 16,
                        Component.translatable("gui.tobacco.side." + SIDE_NAMES[i] + ".short"),
                        () -> click(MachineBlockEntity.BUTTON_FACE_BASE + face));
                sideButtons.add(addRenderableWidget(b));
            }
            y += 54;
        }
        if (sideEnergy()) y += 10 + 58;
        sideH = y - topPos + 4;

        if (manual()) {
            crankButton = addRenderableWidget(new ThemedButton(theme, leftPos + 76, topPos + 55, 36, 14,
                    Component.translatable("gui.tobacco.crank"), () -> click(MachineBlockEntity.BUTTON_CRANK)));
        }
        if (id().equals("pot_still")) {
            collectButton = addRenderableWidget(new ThemedButton(theme, leftPos + 64, topPos + 55, 40, 14,
                    Component.translatable("gui.tobacco.cut_start"), () -> click(PotStillBlockEntity.BUTTON_START)));
            cutButton = addRenderableWidget(new ThemedButton(theme, leftPos + 106, topPos + 55, 38, 14,
                    Component.translatable("gui.tobacco.cut_stop"), () -> click(PotStillBlockEntity.BUTTON_STOP)));
        }
        containerTick();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (redstoneButton != null) {
            redstoneButton.icon(GuiTheme.common("redstone_" + menu.redstone().name().toLowerCase()), 16);
        }
        for (int i = 0; i < sideButtons.size(); i++) {
            sideButtons.get(i).background(GuiTheme.common("face_" + menu.face(sideToFace[i]).name().toLowerCase()));
        }
        if (collectButton != null && cutButton != null) {
            int state = menu.extra(1);
            boolean running = menu.progress() > 0;
            collectButton.active = running && (state & 1) == 0;
            cutButton.active = running && (state & 1) != 0 && (state & 2) == 0;
        }
    }

    // ------------------------------------------------------------------ background

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        Gui.panel(g, theme, x, y, imageWidth, imageHeight);
        if (hasSidePanel()) drawSidePanel(g, x + imageWidth + 2, y);

        if (process()) {
            Gui.inset(g, theme, x + 31, y + 16, 116, 55);
            if (menu.maxEnergy() > 0) Gui.gauge(g, theme, x + 7, y + 17, 10, 54, ratio(menu.energy(), menu.maxEnergy()), "energy_fill");
            if (menu.maxWater() > 0) Gui.gauge(g, theme, x + 19, y + 17, 10, 54, ratio(menu.water(), menu.maxWater()), "water_fill");
        }

        for (int i = 0; i < menu.machineSlots; i++) {
            Slot s = menu.slots.get(i);
            boolean bigOut = process() && spec().outputs() == 1 && i == spec().inputs();
            if (bigOut) Gui.bigSlot(g, theme, x + s.x, y + s.y);
            else Gui.slot(g, theme, x + s.x, y + s.y);
        }
        for (int i = menu.machineSlots; i < menu.slots.size(); i++) {
            Slot s = menu.slots.get(i);
            Gui.slot(g, theme, x + s.x, y + s.y);
        }
        drawUpgradeGhosts(g);

        Rect2i arrow = arrowArea();
        if (arrow != null) Gui.arrow(g, theme, x + arrow.getX(), y + arrow.getY(), menu.progress());

        switch (id()) {
            case "combustion_generator" -> Gui.flame(g, x + 45, y + 54, menu.extra(0) / 1000f);
            case "battery" -> Gui.hGauge(g, theme, x + 40, y + 30, 98, 14, ratio(menu.energy(), menu.maxEnergy()), "energy_fill");
            case "humidor" -> drawHumidity(g, x + 30, y + 87);
            default -> {}
        }
        if (still()) drawThermometer(g, x + 19, y + 17);
    }

    private void drawSidePanel(GuiGraphics g, int sx, int sy) {
        Gui.panel(g, theme, sx, sy, SIDE_W, sideH);
        int y = sy + 6;
        if (hasRedstone()) {
            Gui.centered(g, font, theme, Component.translatable("gui.tobacco.redstone"), sx + SIDE_W / 2, y);
            y += 36;
        }
        if (sided()) {
            Gui.centered(g, font, theme, Component.translatable("gui.tobacco.sides"), sx + SIDE_W / 2, y);
            y += 64;
        }
        if (sideEnergy()) {
            Gui.centered(g, font, theme, Component.translatable("gui.tobacco.energy_title"), sx + SIDE_W / 2, y);
            Gui.gauge(g, theme, sx + 26, y + 11, 14, 56, ratio(menu.energy(), menu.maxEnergy()), "energy_fill");
        }
    }

    /** Faded module icons in empty upgrade slots so their purpose is obvious. */
    private void drawUpgradeGhosts(GuiGraphics g) {
        if (!process()) return;
        for (int i = upgradeStart(); i < menu.machineSlots; i++) {
            Slot s = menu.slots.get(i);
            if (s.hasItem()) continue;
            ItemStack ghost = new ItemStack(i == upgradeStart() ? ModItems.SPEED_MODULE.get() : ModItems.EFFICIENCY_MODULE.get());
            int gx = leftPos + s.x, gy = topPos + s.y;
            g.renderFakeItem(ghost, gx, gy);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(gx, gy, gx + 16, gy + 16, 0xA8303030);
            g.pose().popPose();
        }
    }

    private void drawHumidity(GuiGraphics g, int gx, int gy) {
        int h = menu.extra(0);
        Gui.hGauge(g, theme, gx, gy, 138, 10, h / 100f, "humidity_fill");
        // ideal band 60-75 %
        int inner = 134;
        int a = gx + 2 + inner * 60 / 100, b = gx + 2 + inner * 75 / 100;
        g.fill(a, gy - 2, a + 1, gy + 12, 0xFF2E8B2E);
        g.fill(b, gy - 2, b + 1, gy + 12, 0xFF2E8B2E);
    }

    /** Thermometer with the heads / heart / tails zones and a needle. */
    private void drawThermometer(GuiGraphics g, int tx, int ty) {
        int h = 50;
        g.blitSprite(theme.sprite("gauge"), tx, ty, 10, h + 4);
        int top = ty + 2, bottom = ty + 2 + h;
        int headsY = bottom - Math.round(h * PotStillBlockEntity.HEADS_END);
        int tailsY = bottom - Math.round(h * PotStillBlockEntity.TAILS_START);
        g.fill(tx + 2, headsY, tx + 8, bottom, 0xFFB03030);
        g.fill(tx + 2, tailsY, tx + 8, headsY, 0xFF2E8B2E);
        g.fill(tx + 2, top, tx + 8, tailsY, 0xFFB07030);
        int level = bottom - Math.round(h * menu.progress());
        g.fill(tx - 2, level, tx + 12, level + 1, 0xFFFFFFFF);
        g.fill(tx - 3, level - 1, tx - 2, level + 2, 0xFFFFFFFF);
    }

    private static float ratio(int a, int b) {
        return b <= 0 ? 0 : (float) a / b;
    }

    // ------------------------------------------------------------------ labels

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, theme.title, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, theme.text, false);

        Status status = menu.status();
        if (status != Status.NONE) {
            Component text = Component.translatable("gui.tobacco.status." + status.key());
            int w = font.width(text);
            int sx = imageWidth - 8 - w;
            g.blitSprite(GuiTheme.common(statusIcon(status)), sx - 12, inventoryLabelY - 1, 9, 9);
            g.drawString(font, text, sx, inventoryLabelY, statusColor(status), false);
        }

        switch (id()) {
            case "combustion_generator" -> {
                if (menu.active()) g.drawString(font, Component.literal("+40 FE/t"), 66, 40, 0xFFE08A, true);
            }
            case "battery" -> {
                Component e = Component.translatable("gui.tobacco.energy", menu.energy(), menu.maxEnergy());
                g.drawString(font, e, 89 - font.width(e) / 2, 50, 0xFFFFFF, true);
            }
            case "humidor" -> {
                Gui.label(g, font, theme, Component.translatable("gui.tobacco.sponge"), 8, 73);
                int h = menu.extra(0);
                Component hum = Component.translatable("gui.tobacco.humidity", h);
                g.drawString(font, hum, imageWidth - 8 - font.width(hum), 73, h >= 60 && h <= 75 ? 0x2E7D2E : 0x9E2A2A, false);
            }
            case "vending_machine" -> {
                Component price = Component.translatable("gui.tobacco.price");
                Gui.label(g, font, theme, price, 76 - font.width(price), 56);
                Gui.label(g, font, theme, Component.translatable("gui.tobacco.earnings"), 8, 73);
            }
            default -> {}
        }
        if (still()) {
            // "84 °C - Heart" above the arrow, coloured by zone
            String zone = zone(menu.progress());
            Component temp = Component.translatable("gui.tobacco.temperature", menu.extra(0));
            if (menu.progress() > 0) temp = temp.copy().append(" - ").append(Component.translatable("gui.tobacco.zone." + zone));
            int color = menu.progress() > 0 ? zoneColor(zone) : 0xFFFFFF;
            g.drawString(font, temp, 89 - font.width(temp) / 2, 20, color, true);
        }
    }

    private static String zone(float frac) {
        return frac < PotStillBlockEntity.HEADS_END ? "heads" : frac > PotStillBlockEntity.TAILS_START ? "tails" : "heart";
    }

    private static int zoneColor(String zone) {
        return zone.equals("heart") ? 0x7CF07C : 0xFF7A6A;
    }

    private static String statusIcon(Status s) {
        return switch (s) {
            case WORKING, AGING -> "status_working";
            case NO_POWER, ENERGY_FULL -> "status_power";
            case NO_HEAT, NO_FUEL -> "status_heat";
            case NO_SUN -> "status_sun";
            case REDSTONE -> "status_redstone";
            case OUTPUT_FULL -> "status_full";
            case CRANK -> "status_hand";
            case TOO_DRY -> "status_warning";
            default -> "status_idle";
        };
    }

    private int statusColor(Status s) {
        return switch (s) {
            case WORKING, AGING -> 0x2E7D2E;
            case IDLE, ENERGY_FULL -> theme.text;
            case CRANK -> 0x8A5A10;
            default -> 0x9E2A2A;
        };
    }

    // ------------------------------------------------------------------ tooltips

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        List<Component> tip = tooltipAt(mouseX - leftPos, mouseY - topPos, mouseX, mouseY);
        if (!tip.isEmpty()) g.renderComponentTooltip(font, tip, mouseX, mouseY);
    }

    private List<Component> tooltipAt(int x, int y, int mouseX, int mouseY) {
        List<Component> tip = new ArrayList<>();
        if (process() && menu.maxEnergy() > 0 && Gui.in(x, y, 7, 17, 10, 54)) energyTip(tip);
        else if (process() && menu.maxWater() > 0 && Gui.in(x, y, 19, 17, 10, 54)) {
            tip.add(Component.translatable("gui.tobacco.water", menu.water(), menu.maxWater()));
        } else if (arrowArea() != null && Gui.in(x, y, 82, 35, 24, 17)) {
            tip.add(Component.translatable("gui.tobacco.progress", Math.round(menu.progress() * 100)));
        } else if (id().equals("battery") && Gui.in(x, y, 40, 30, 98, 14)) energyTip(tip);
        else if (id().equals("combustion_generator") && Gui.in(x, y, 45, 54, 14, 14)) {
            tip.add(Component.translatable("gui.tobacco.burn", menu.extra(0) / 10));
        } else if (id().equals("humidor") && Gui.in(x, y, 30, 87, 138, 10)) {
            tip.add(Component.translatable("gui.tobacco.humidity", menu.extra(0)));
            tip.add(Component.translatable("gui.tobacco.humidity_hint").withStyle(ChatFormatting.GRAY));
        } else if (still() && Gui.in(x, y, 17, 14, 14, 60)) {
            tip.add(Component.translatable("gui.tobacco.temperature", menu.extra(0)));
            tip.add(Component.translatable("gui.tobacco.cut_help").withStyle(ChatFormatting.GRAY));
        } else if (Gui.in(x, y, imageWidth - 120, inventoryLabelY - 2, 112, 11) && menu.status() != Status.NONE) {
            tip.add(Component.translatable("gui.tobacco.status." + menu.status().key()));
            tip.add(Component.translatable("gui.tobacco.status." + menu.status().key() + ".hint").withStyle(ChatFormatting.GRAY));
        } else if (id().equals("pot_still") && collectButton != null && (collectButton.isHovered() || cutButton.isHovered())) {
            int state = menu.extra(1);
            String key = (state & 2) != 0 ? "gui.tobacco.cut_done" : (state & 1) != 0 ? "gui.tobacco.cut_collecting" : "gui.tobacco.cut_waiting";
            tip.add(Component.translatable(key));
        } else if (crankButton != null && crankButton.isHovered()) {
            tip.add(Component.translatable("gui.tobacco.crank_hint").withStyle(ChatFormatting.GRAY));
        } else if (redstoneButton != null && redstoneButton.isHovered()) {
            String mode = menu.redstone().name().toLowerCase();
            tip.add(Component.translatable("gui.tobacco.redstone").append(": ").append(Component.translatable("gui.tobacco.redstone." + mode)));
            tip.add(Component.translatable("gui.tobacco.redstone." + mode + ".desc").withStyle(ChatFormatting.GRAY));
            tip.add(Component.translatable("gui.tobacco.click_to_change").withStyle(ChatFormatting.DARK_GRAY));
        } else if (hasSidePanel() && sideEnergy() && Gui.in(mouseX, mouseY, leftPos + imageWidth + 28, topPos + 17, 14, 56)) {
            energyTip(tip);
        } else {
            for (int i = 0; i < sideButtons.size(); i++) {
                if (!sideButtons.get(i).isHovered()) continue;
                Face f = menu.face(sideToFace[i]);
                tip.add(Component.translatable("gui.tobacco.side_tooltip",
                        Component.translatable("gui.tobacco.side." + SIDE_NAMES[i]),
                        Component.translatable("direction.tobacco." + Direction.from3DDataValue(sideToFace[i]).getName()),
                        Component.translatable("gui.tobacco.face." + f.name().toLowerCase())));
                tip.add(Component.translatable("gui.tobacco.face." + f.name().toLowerCase() + ".desc").withStyle(ChatFormatting.GRAY));
                tip.add(Component.translatable("gui.tobacco.click_to_change").withStyle(ChatFormatting.DARK_GRAY));
            }
            if (hoveredSlot != null && !hoveredSlot.hasItem() && process()) {
                int index = menu.slots.indexOf(hoveredSlot);
                if (index >= upgradeStart() && index < menu.machineSlots) {
                    tip.add(Component.translatable("gui.tobacco.upgrade_slot"));
                    tip.add(Component.translatable("gui.tobacco.upgrade_speed").withStyle(ChatFormatting.GRAY));
                    tip.add(Component.translatable("gui.tobacco.upgrade_efficiency").withStyle(ChatFormatting.GRAY));
                }
            }
            if (hoveredSlot != null && !hoveredSlot.hasItem() && id().equals("vending_machine")
                    && menu.slots.indexOf(hoveredSlot) == ServiceBlockEntity.PRICE_SLOT) {
                tip.add(Component.translatable("gui.tobacco.price_hint").withStyle(ChatFormatting.GRAY));
            }
        }
        return tip;
    }

    private void energyTip(List<Component> tip) {
        tip.add(Component.translatable("gui.tobacco.energy", menu.energy(), menu.maxEnergy()));
        if (spec().fePerTick() > 0) tip.add(Component.translatable("gui.tobacco.energy_usage", spec().fePerTick()).withStyle(ChatFormatting.GRAY));
    }
}
