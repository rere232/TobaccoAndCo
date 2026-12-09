package ch.rere232.tobacco.client;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Button drawn with the screen's theme; shows a label, an icon, or both (icon on the left). */
class ThemedButton extends AbstractButton {
    private final GuiTheme theme;
    private final Runnable action;
    @Nullable private ResourceLocation icon;
    private int iconSize = 16;
    /** When set, replaces the button background (used by the side tiles). */
    @Nullable private ResourceLocation background;

    ThemedButton(GuiTheme theme, int x, int y, int w, int h, Component label, Runnable action) {
        super(x, y, w, h, label);
        this.theme = theme;
        this.action = action;
    }

    ThemedButton icon(@Nullable ResourceLocation icon, int size) {
        this.icon = icon;
        this.iconSize = size;
        return this;
    }

    ThemedButton background(@Nullable ResourceLocation background) {
        this.background = background;
        return this;
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (background != null) {
            g.blitSprite(background, getX(), getY(), width, height);
            if (isHoveredOrFocused() && active) g.blitSprite(GuiTheme.common("face_highlight"), getX(), getY(), width, height);
        } else {
            String sprite = !active ? "button_disabled" : isHoveredOrFocused() ? "button_hover" : "button";
            g.blitSprite(theme.sprite(sprite), getX(), getY(), width, height);
        }
        var font = Minecraft.getInstance().font;
        Component msg = getMessage();
        boolean hasText = !msg.getString().isEmpty();
        int textW = hasText ? font.width(msg) : 0;
        int content = (icon != null ? iconSize : 0) + (icon != null && hasText ? 3 : 0) + textW;
        int x = getX() + (width - content) / 2;
        if (icon != null) {
            g.blitSprite(icon, x, getY() + (height - iconSize) / 2, iconSize, iconSize);
            x += iconSize + 3;
        }
        if (hasText) {
            int color = background != null ? 0xFFFFFF : active ? (isHoveredOrFocused() ? 0xFFFFFF : 0xF0F0F0) : 0x9A9A9A;
            g.drawString(font, msg, x, getY() + (height - 8) / 2, color, true);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
