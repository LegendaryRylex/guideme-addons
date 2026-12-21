package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytNode;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;
import net.minecraft.world.item.ItemStack;

public final class ButtonTag extends BlockTagCompiler {

    private static final int BORDER = 1;
    private static final int INLINE_PADDING = 2;

    private static boolean inText(LytBlockContainer parent, MdxJsxElementFields el) {
        String side = el.getAttributeString("float", "none");
        return !(parent instanceof LytNode) && !side.equals("left") && !side.equals("right");
    }

    static ColorValue textColor(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        return Ui.or(Attrs.color(compiler, parent, el, "textColor"), ConstantColor.WHITE);
    }

    static GmBox styled(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el, ColorValue textColor) {
        GmBox button = new GmBox();
        button.setDirection(GmBox.Direction.ROW);
        button.setAlign(GmBox.Align.CENTER);
        button.setGap(4);
        button.setPaddingLeft(10);
        button.setPaddingRight(10);
        if (inText(parent, el)) {
            button.setPaddingTop(INLINE_PADDING);
            button.setPaddingBottom(INLINE_PADDING);
            button.setMarginTop(-(INLINE_PADDING + BORDER));
        } else {
            button.setPaddingTop(4);
            button.setPaddingBottom(4);
            button.setMarginTop(2);
            button.setMarginBottom(2);
        }
        button.setBackground(new ConstantColor(0xFF2F5F8F));
        button.setHoverBackground(new ConstantColor(0x30FFFFFF));
        button.setBorder(Ui.line(new ConstantColor(0xFF4F7FAF), BORDER));
        BoxAttrs.apply(compiler, parent, el, button, false);
        button.modifyStyle(style -> style.color(textColor));
        return button;
    }

    @Override
    public Set<String> getTagNames() {
        return Set.of("Button");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        GmBox button = styled(compiler, parent, el, textColor(compiler, parent, el));

        String href = Attrs.string(compiler, el, "href");
        if (href == null) {
            parent.appendError(compiler, "Missing href attribute", el);
        } else {
            button.setOnClick(Links.resolve(compiler, parent, el, href));
        }

        ItemStack icon = Ui.item(compiler, parent, el, "icon");
        if (icon != null) {
            button.append(GmIcon.item(icon, 12));
        }
        GmBox label = new GmBox();
        label.setFullWidth(false);
        Ui.compileContent(compiler, el, label);
        button.append(label);
        parent.append(button);
    }
}
