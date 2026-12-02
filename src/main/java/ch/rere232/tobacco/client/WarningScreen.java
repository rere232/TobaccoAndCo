package ch.rere232.tobacco.client;

import ch.rere232.tobacco.TobaccoConfig;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** First-launch warning (sections 1 and 11). Can be disabled permanently. */
public class WarningScreen extends Screen {
    private static final Component TITLE = Component.translatable("screen.tobacco.warning.title");
    private static final Component TEXT = Component.translatable("screen.tobacco.warning.text");

    private final Screen next;
    private MultiLineLabel label = MultiLineLabel.EMPTY;

    public WarningScreen(Screen next) {
        super(TITLE);
        this.next = next;
    }

    @Override
    protected void init() {
        label = MultiLineLabel.create(font, TEXT, width - 60);
        int y = Math.min(height - 30, 70 + label.getLineCount() * 10 + 20);
        addRenderableWidget(Button.builder(CommonComponents.GUI_PROCEED, b -> onClose())
                .bounds(width / 2 - 155, y, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.tobacco.warning.dont_show"), b -> {
            TobaccoConfig.WARNING_SCREEN.set(false);
            TobaccoConfig.WARNING_SCREEN.save();
            onClose();
        }).bounds(width / 2 + 5, y, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, width / 2, 40, 0xFFAA00);
        label.renderCentered(g, width / 2, 70);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(next);
    }
}
