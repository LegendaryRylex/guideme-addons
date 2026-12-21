package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.FlowTagCompiler;
import guideme.document.flow.LytFlowParent;
import guideme.document.flow.LytFlowSpan;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.TextStyle;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

public final class SpanTag extends FlowTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Span");
    }

    @Override
    protected void compile(PageCompiler compiler, LytFlowParent parent, MdxJsxElementFields el) {
        TextStyle.Builder style = TextStyle.builder();

        ColorValue color = Attrs.color(compiler, parent, el, "color");
        if (color != null) {
            style.color(color);
        }
        if (Attrs.string(compiler, el, "fontSize") != null) {
            style.fontScale(Attrs.decimal(compiler, parent, el, "fontSize", 1f));
        }
        style.bold(Attrs.flag(compiler, parent, el, "bold"));
        style.italic(Attrs.flag(compiler, parent, el, "italic"));
        style.underlined(Attrs.flag(compiler, parent, el, "underline"));
        style.strikethrough(Attrs.flag(compiler, parent, el, "strikethrough"));
        style.dropShadow(Attrs.flag(compiler, parent, el, "shadow"));

        String font = Attrs.string(compiler, el, "font");
        if (font != null) {
            ResourceLocation fontId = ResourceLocation.tryParse(font.trim());
            if (fontId == null) {
                parent.appendError(compiler, "font is not a valid id: \"" + font + "\"", el);
            } else {
                style.font(fontId);
            }
        }

        LytFlowSpan span = new LytFlowSpan();
        span.setStyle(style.build());
        parent.append(span);
        compiler.compileFlowContext(el.children(), span);
    }
}
