package dev.rylex.gmaddons.client.search;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class TextLink extends AbstractWidget {
    private static final int NORMAL = 0xFF8A8A8A;
    private static final int HOVER = 0xFFFFFFFF;

    private final Runnable action;

    TextLink(int x, int y, Component text, Runnable action) {
        super(x, y, Minecraft.getInstance().font.width(text), 14, text);
        this.action = action;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        Component text = isHoveredOrFocused()
                ? getMessage().copy().withStyle(style -> style.withUnderlined(true))
                : getMessage();
        graphics.text(
                font,
                text,
                getX(),
                getY() + (getHeight() - font.lineHeight) / 2 + 1,
                isHoveredOrFocused() ? HOVER : NORMAL,
                false);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
