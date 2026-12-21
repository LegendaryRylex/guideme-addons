package dev.rylex.gmaddons.client.look;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import guideme.color.ColorValue;
import guideme.color.LightDarkMode;
import guideme.color.SymbolicColor;
import guideme.document.LytRect;
import guideme.render.RenderContext;
import guideme.style.BorderStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2f;

public final class RecipeLook {
    private final Background fill;
    private final BorderStyle border;
    private final ColorValue text;
    private RenderContext lastContext;
    private Themed lastThemed;

    public RecipeLook(Background fill, BorderStyle border, ColorValue text) {
        this.fill = fill;
        this.border = border;
        this.text = text;
    }

    public boolean isEmpty() {
        return fill.isEmpty() && border == null && text == null;
    }

    public RenderContext wrap(RenderContext context) {
        if (context instanceof Themed) {
            return context;
        }
        if (context != lastContext) {
            lastContext = context;
            lastThemed = new Themed(context, this);
        }
        return lastThemed;
    }

    private ColorValue recolor(ColorValue color) {
        return text != null && color == SymbolicColor.CRAFTING_RECIPE_TYPE ? text : color;
    }

    private void paintPanel(RenderContext context, LytRect area) {
        fill.paint(context, area, context.viewport());
        if (border == null || border.width() <= 0) {
            return;
        }
        int width = Math.min(border.width(), Math.min(area.width(), area.height()) / 2);
        ColorValue color = border.color();
        context.fillRect(area.x(), area.y(), area.width(), width, color);
        context.fillRect(area.x(), area.bottom() - width, area.width(), width, color);
        context.fillRect(area.x(), area.y() + width, width, area.height() - 2 * width, color);
        context.fillRect(area.right() - width, area.y() + width, width, area.height() - 2 * width, color);
    }

    private record Themed(RenderContext inner, RecipeLook look) implements RenderContext {
        @Override
        public LightDarkMode lightDarkMode() {
            return inner.lightDarkMode();
        }

        @Override
        public GuiGraphicsExtractor guiGraphics() {
            return inner.guiGraphics();
        }

        @Override
        public LytRect viewport() {
            return inner.viewport();
        }

        @Override
        public int resolveColor(ColorValue color) {
            return inner.resolveColor(look.recolor(color));
        }

        @Override
        public void fillRect(
                RenderPipeline pipeline,
                LytRect rect,
                ColorValue topLeft,
                ColorValue topRight,
                ColorValue bottomRight,
                ColorValue bottomLeft) {
            inner.fillRect(
                    pipeline,
                    rect,
                    look.recolor(topLeft),
                    look.recolor(topRight),
                    look.recolor(bottomRight),
                    look.recolor(bottomLeft));
        }

        @Override
        public void fillTexturedRect(
                LytRect rect,
                Identifier texture,
                ColorValue topLeft,
                ColorValue topRight,
                ColorValue bottomRight,
                ColorValue bottomLeft,
                float u0,
                float v0,
                float u1,
                float v1) {
            inner.fillTexturedRect(
                    rect,
                    texture,
                    look.recolor(topLeft),
                    look.recolor(topRight),
                    look.recolor(bottomRight),
                    look.recolor(bottomLeft),
                    u0,
                    v0,
                    u1,
                    v1);
        }

        @Override
        public void fillTriangle(Vector2f p1, Vector2f p2, Vector2f p3, ColorValue color) {
            inner.fillTriangle(p1, p2, p3, look.recolor(color));
        }

        @Override
        public void renderItem(ItemStack stack, int x, int y, int z, float width, float height) {
            inner.renderItem(stack, x, y, z, width, height);
        }

        @Override
        public void pushScissor(LytRect bounds) {
            inner.pushScissor(bounds);
        }

        @Override
        public void popScissor() {
            inner.popScissor();
        }

        @Override
        public void renderPanel(LytRect bounds) {
            if (look.fill.isEmpty()) {
                inner.renderPanel(bounds);
            }
            look.paintPanel(this, bounds);
        }
    }
}
