package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.LytRect;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.RenderContext;
import guideme.style.TextAlignment;
import guideme.style.TextStyle;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;

public final class ProgressTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Progress");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        float max = Attrs.decimal(compiler, parent, el, "max", 100f);
        float value = Attrs.decimal(compiler, parent, el, "value", 0f);
        if (max <= 0) {
            parent.appendError(compiler, "max must be above 0", el);
            return;
        }
        float ratio = Math.max(0f, Math.min(1f, value / max));
        ColorValue fill = Ui.or(Attrs.color(compiler, parent, el, "color"), new ConstantColor(0xFF4CAF50));
        ColorValue track = Ui.or(Attrs.color(compiler, parent, el, "trackColor"), new ConstantColor(0x40FFFFFF));
        int height = Attrs.integer(compiler, parent, el, "height", 10, 2);

        Bar bar = new Bar(ratio, fill, track);
        bar.setFullWidth(true);
        bar.setMarginTop(4);
        bar.setMarginBottom(4);
        bar.setMinHeight(height);
        BoxAttrs.apply(compiler, parent, el, bar, true);
        String label = Attrs.string(compiler, el, "label");
        if (label != null) {
            bar.setPaddingTop(Math.max(0, (height - 8) / 2));
            ColorValue textColor = Ui.or(Attrs.color(compiler, parent, el, "textColor"), ConstantColor.WHITE);
            bar.append(Ui.text(
                    label,
                    TextStyle.builder()
                            .color(textColor)
                            .alignment(TextAlignment.CENTER)
                            .dropShadow(true)
                            .build()));
        }
        parent.append(bar);
    }

    private static final class Bar extends GmBox {
        private final float ratio;
        private final ColorValue fill;
        private final ColorValue track;

        private Bar(float ratio, ColorValue fill, ColorValue track) {
            this.ratio = ratio;
            this.fill = fill;
            this.track = track;
        }

        @Override
        public void renderBatch(RenderContext context, MultiBufferSource buffers) {
            LytRect bounds = getBounds();
            context.fillRect(bounds, track);
            int filled = Math.round(bounds.width() * ratio);
            if (filled > 0) {
                context.fillRect(bounds.withWidth(filled), fill);
            }
            super.renderBatch(context, buffers);
        }
    }
}
