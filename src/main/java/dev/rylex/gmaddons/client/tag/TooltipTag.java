package dev.rylex.gmaddons.client.tag;

import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.TagCompiler;
import guideme.document.LytErrorSink;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytParagraph;
import guideme.document.flow.LytFlowParent;
import guideme.document.flow.LytTooltipSpan;
import guideme.document.interaction.ContentTooltip;
import guideme.document.interaction.GuideTooltip;
import guideme.document.interaction.TextTooltip;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.mdx.model.MdxJsxFlowElement;
import guideme.libs.mdast.mdx.model.MdxJsxTextElement;
import java.util.List;
import java.util.Set;

public final class TooltipTag implements TagCompiler {
    private static final String CONTENT = "TooltipContent";
    private static final int WRAP_WIDTH = 200;

    @Override
    public Set<String> getTagNames() {
        return Set.of("Tooltip");
    }

    @Override
    public void compileFlowContext(PageCompiler compiler, LytFlowParent parent, MdxJsxTextElement el) {
        GuideTooltip tooltip = tooltip(compiler, parent, el);
        if (tooltip == null) {
            return;
        }
        LytTooltipSpan span = new LytTooltipSpan();
        span.setTooltip(tooltip);
        if (!Boolean.FALSE.equals(Attrs.flag(compiler, parent, el, "underline"))) {
            span.modifyStyle(style -> style.underlined(true));
        }
        parent.append(span);
        compiler.compileFlowContext(Ui.without(el, CONTENT), span);
    }

    @Override
    public void compileBlockContext(PageCompiler compiler, LytBlockContainer parent, MdxJsxFlowElement el) {
        GuideTooltip tooltip = tooltip(compiler, parent, el);
        if (tooltip == null) {
            return;
        }
        GmBox box = new GmBox();
        BoxAttrs.apply(compiler, parent, el, box, false);
        box.setTooltip(tooltip);
        compiler.compileBlockContext(Ui.blocks(compiler, Ui.without(el, CONTENT)), box);
        BoxAttrs.finishChildren(box);
        parent.append(box);
    }

    private static GuideTooltip tooltip(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el) {
        List<MdxJsxElementFields> contents = Ui.childTags(el, CONTENT);
        if (!contents.isEmpty()) {
            GmBox box = new GmBox();
            box.setFullWidth(false);
            box.setMaxWidth(new ValueParser.Length(WRAP_WIDTH, false));
            MdxJsxElementFields content = contents.getFirst();
            if (content instanceof MdxJsxFlowElement) {
                compiler.compileBlockContext(content.children(), box);
            } else {
                LytParagraph paragraph = Ui.text("");
                compiler.compileFlowContext(content.children(), paragraph);
                box.append(paragraph);
            }
            BoxAttrs.finishChildren(box);
            return new ContentTooltip(box);
        }
        String text = Attrs.string(compiler, el, "text");
        if (text == null) {
            sink.appendError(compiler, "Tooltip needs a text attribute or a TooltipContent tag", el);
            return null;
        }
        return new TextTooltip(Ui.wrap(text, WRAP_WIDTH));
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        indexer.indexContent(el.children(), sink);
        String text = Attrs.string(el, "text");
        if (text != null) {
            sink.appendText(el, text);
        }
    }
}
