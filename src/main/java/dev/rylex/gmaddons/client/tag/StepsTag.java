package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.LytRect;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.RenderContext;
import guideme.style.TextAlignment;
import guideme.style.TextStyle;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;

public final class StepsTag extends BlockTagCompiler {
    private static final String STEP = "Step";
    private static final int MARKER = 14;

    @Override
    public Set<String> getTagNames() {
        return Set.of("Steps");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        Ui.requireOnly(compiler, parent, el, STEP);
        List<MdxJsxElementFields> steps = Ui.childTags(el, STEP);
        if (steps.isEmpty()) {
            parent.appendError(compiler, "Steps needs at least one Step", el);
            return;
        }
        ColorValue accent = Ui.or(Attrs.color(compiler, parent, el, "accent"), Ui.ACCENT);
        ColorValue line = Ui.or(Attrs.color(compiler, parent, el, "lineColor"), Ui.BORDER);
        ColorValue markerText = Ui.or(Attrs.color(compiler, parent, el, "markerText"), ConstantColor.WHITE);
        int gap = Attrs.integer(compiler, parent, el, "gap", 8, 0);

        GmBox list = new GmBox();
        list.setFullWidth(true);
        list.setMarginTop(5);
        list.setMarginBottom(5);
        for (int i = 0; i < steps.size(); i++) {
            MdxJsxElementFields step = steps.get(i);
            boolean last = i == steps.size() - 1;
            StepRow row = new StepRow(last ? null : line);
            row.setDirection(GmBox.Direction.ROW);
            row.setGap(6);
            row.setFullWidth(true);
            row.setWrap(false);
            if (!last) {
                row.setPaddingBottom(gap);
            }

            GmBox marker = new GmBox();
            marker.setWidth(new ValueParser.Length(MARKER, false));
            marker.setMinHeight(MARKER);
            marker.setPaddingTop(3);
            marker.setBackground(accent);
            String label = Attrs.string(compiler, step, "marker");
            marker.append(Ui.text(
                    label != null ? label : Integer.toString(i + 1),
                    TextStyle.builder()
                            .color(markerText)
                            .bold(true)
                            .fontScale(0.8f)
                            .alignment(TextAlignment.CENTER)
                            .build()));
            row.append(marker);

            GmBox content = new GmBox();
            content.setGrow(1);
            content.setFullWidth(true);
            content.setGap(2);
            String title = Attrs.string(compiler, step, "title");
            if (title != null) {
                content.append(Ui.text(title, TextStyle.builder().bold(true).build()));
            }
            GmBox body = new GmBox();
            body.setFullWidth(true);
            Ui.compileContent(compiler, step, body);
            if (!body.getChildren().isEmpty()) {
                content.append(body);
            }
            row.append(content);
            list.append(row);
        }
        parent.append(list);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        for (MdxJsxElementFields step : Ui.childTags(el, STEP)) {
            String title = Attrs.string(step, "title");
            if (title != null) {
                sink.appendText(step, title);
            }
            indexer.indexContent(step.children(), sink);
        }
    }

    private static final class StepRow extends GmBox {
        private final ColorValue line;

        private StepRow(ColorValue line) {
            this.line = line;
        }

        @Override
        public void renderBatch(RenderContext context, MultiBufferSource buffers) {
            if (line != null) {
                LytRect bounds = getBounds();
                int x = bounds.x() + MARKER / 2;
                context.fillRect(new LytRect(x, bounds.y() + MARKER, 1, bounds.height() - MARKER), line);
            }
            super.renderBatch(context, buffers);
        }
    }
}
