package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;

public final class BadgeTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Badge");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        GmBox badge = new GmBox();
        badge.setFullWidth(false);
        badge.setPaddingTop(1);
        badge.setPaddingBottom(0);
        badge.setPaddingLeft(3);
        badge.setPaddingRight(3);
        ColorValue color = Ui.or(Attrs.color(compiler, parent, el, "color"), new ConstantColor(0xFF3A7A3A));
        badge.setBackground(color);
        BoxAttrs.apply(compiler, parent, el, badge, false);
        ColorValue textColor = Ui.or(Attrs.color(compiler, parent, el, "textColor"), ConstantColor.WHITE);
        float scale = Attrs.decimal(compiler, parent, el, "fontSize", 0.8f);
        badge.modifyStyle(style -> style.color(textColor).fontScale(scale));
        Ui.compileContent(compiler, el, badge);
        parent.append(badge);
    }
}
