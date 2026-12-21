package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.color.LightDarkMode;
import guideme.document.LytRect;
import guideme.document.block.LytNode;
import guideme.document.block.LytVisitor;
import guideme.render.RenderContext;
import guideme.scene.LytGuidebookScene;
import guideme.style.ResolvedTextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;

final class Obscured extends GmBox {
    private static final ColorValue BLANK = new ConstantColor(0x60808080);
    private static final ColorValue SCENE_BLANK = new ConstantColor(0xFF606060);
    private static final int FILLER = '#';

    private static final Map<String, int[]> GLYPHS_BY_WIDTH = new HashMap<>();

    private final List<LytGuidebookScene> scenes = new ArrayList<>();

    void hideScenes() {
        visit(
                new LytVisitor() {
                    @Override
                    public Result beforeNode(LytNode node) {
                        if (node instanceof LytGuidebookScene scene) {
                            scenes.add(scene);
                        }
                        return Result.CONTINUE;
                    }
                },
                true);
    }

    @Override
    public void renderBatch(RenderContext context, MultiBufferSource buffers) {
        super.renderBatch(new Blanked(context), buffers);
    }

    @Override
    public void render(RenderContext context) {
        super.render(new Blanked(context));
        for (LytGuidebookScene scene : scenes) {
            context.fillRect(scene.getBounds(), SCENE_BLANK);
        }
    }

    @Override
    public LytNode pickNode(int x, int y) {
        return getBounds().contains(x, y) ? this : null;
    }

    private record Blanked(RenderContext inner) implements RenderContext {
        @Override
        public LightDarkMode lightDarkMode() {
            return inner.lightDarkMode();
        }

        @Override
        public GuiGraphics guiGraphics() {
            return inner.guiGraphics();
        }

        @Override
        public LytRect viewport() {
            return inner.viewport();
        }

        @Override
        public int resolveColor(ColorValue color) {
            return inner.resolveColor(color);
        }

        @Override
        public void fillRect(
                LytRect rect, ColorValue topLeft, ColorValue topRight, ColorValue bottomRight, ColorValue bottomLeft) {
            inner.fillRect(rect, topLeft, topRight, bottomRight, bottomLeft);
        }

        @Override
        public void fillTexturedRect(
                LytRect rect,
                AbstractTexture texture,
                ColorValue topLeft,
                ColorValue topRight,
                ColorValue bottomRight,
                ColorValue bottomLeft,
                float u0,
                float v0,
                float u1,
                float v1) {
            inner.fillRect(rect, BLANK);
        }

        @Override
        public void fillTriangle(Vec2 p1, Vec2 p2, Vec2 p3, ColorValue color) {
            inner.fillTriangle(p1, p2, p3, color);
        }

        @Override
        public void renderItem(ItemStack stack, int x, int y, int z, float width, float height) {
            inner.fillRect(new LytRect(x, y, Math.round(width), Math.round(height)), BLANK);
        }

        @Override
        public void renderText(String text, ResolvedTextStyle style, float x, float y) {
            inner.renderText(scramble(text, style), style, x, y);
        }

        @Override
        public void renderTextInBatch(
                String text, ResolvedTextStyle style, float x, float y, MultiBufferSource buffers) {
            inner.renderTextInBatch(scramble(text, style), style, x, y, buffers);
        }

        private String scramble(String text, ResolvedTextStyle style) {
            StringBuilder out = new StringBuilder(text.length());
            text.codePoints().forEach(codePoint -> {
                if (Character.isWhitespace(codePoint)) {
                    out.appendCodePoint(codePoint);
                    return;
                }
                int[] glyphs = glyphs(inner.getAdvance(codePoint, style), style);
                int pick = glyphs.length == 0
                        ? FILLER
                        : glyphs[ThreadLocalRandom.current().nextInt(glyphs.length)];
                if (pick == codePoint && glyphs.length > 1) {
                    pick = glyphs[(indexOf(glyphs, pick) + 1) % glyphs.length];
                }
                out.appendCodePoint(pick);
            });
            return out.toString();
        }

        private static int indexOf(int[] values, int value) {
            for (int i = 0; i < values.length; i++) {
                if (values[i] == value) {
                    return i;
                }
            }
            return 0;
        }

        private int[] glyphs(float advance, ResolvedTextStyle style) {
            return GLYPHS_BY_WIDTH.computeIfAbsent(
                    style.font() + "|" + style.bold() + "|" + advance, key -> IntStream.rangeClosed(33, 126)
                            .filter(codePoint -> inner.getAdvance(codePoint, style) == advance)
                            .toArray());
        }

        @Override
        public void pushScissor(LytRect bounds) {
            inner.pushScissor(bounds);
        }

        @Override
        public void popScissor() {
            inner.popScissor();
        }
    }
}
