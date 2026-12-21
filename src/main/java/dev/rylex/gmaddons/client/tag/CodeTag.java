package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.model.MdAstAnyContent;
import guideme.libs.mdast.model.MdAstCode;
import guideme.style.TextStyle;
import guideme.style.WhiteSpaceMode;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class CodeTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Code");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        MdAstCode code = null;
        for (MdAstAnyContent child : el.children()) {
            if (child instanceof MdAstCode found) {
                code = found;
                break;
            }
        }
        if (code == null) {
            parent.appendError(compiler, "Code needs a fenced code block inside it", el);
            return;
        }
        String source = code.value;
        int key = PageState.key(el, "Code");
        boolean copied = PageState.get(compiler, key, 0) == 1;
        ColorValue background = Ui.or(Attrs.color(compiler, parent, el, "background"), new ConstantColor(0xFF1E1F24));
        ColorValue textColor = Ui.or(Attrs.color(compiler, parent, el, "textColor"), new ConstantColor(0xFFE0E3EA));

        GmBox box = new GmBox();
        box.setFullWidth(true);
        box.setMarginTop(5);
        box.setMarginBottom(5);
        box.setBackground(background);
        box.setBorder(Ui.line(new ConstantColor(0xFF3A3D46), 1));
        BoxAttrs.apply(compiler, parent, el, box, true);

        GmBox header = new GmBox();
        header.setDirection(GmBox.Direction.ROW);
        header.setJustify(GmBox.Justify.SPACE_BETWEEN);
        header.setAlign(GmBox.Align.CENTER);
        header.setFullWidth(true);
        header.setPaddingLeft(4);
        header.setBorderBottom(Ui.line(new ConstantColor(0xFF3A3D46), 1));
        String title = Attrs.string(compiler, el, "title");
        if (title == null && code.lang != null) {
            title = code.lang;
        }
        header.append(Ui.text(
                title == null ? "" : title,
                TextStyle.builder().color(new ConstantColor(0xFF9AA0AD)).build()));
        GmBox copy = Ui.button(
                Ui.translate(copied ? "gmaddons.code.copied" : "gmaddons.code.copy"),
                TextStyle.builder().color(new ConstantColor(0xFF9AA0AD)).build(),
                2,
                6);
        copy.setHoverBackground(new ConstantColor(0x30FFFFFF));
        ResourceLocation pageId = compiler.getPageId();
        copy.setOnClick(Links.withSound(host -> {
            Minecraft.getInstance().keyboardHandler.setClipboard(source);
            PageState.set(pageId, key, 1);
            host.reloadPage();
        }));
        header.append(copy);
        box.append(header);

        GmBox lines = new GmBox();
        lines.setFullWidth(true);
        lines.setPadding(4);
        lines.setGap(1);
        TextStyle lineStyle = TextStyle.builder()
                .color(textColor)
                .whiteSpace(WhiteSpaceMode.PRE_WRAP)
                .build();
        for (String line : source.split("\n", -1)) {
            lines.append(Ui.text(line.isEmpty() ? " " : line, lineStyle));
        }
        box.append(lines);
        parent.append(box);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        for (MdAstAnyContent child : el.children()) {
            if (child instanceof MdAstCode code) {
                sink.appendText(code, code.value);
            }
        }
    }
}
