package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.TextStyle;
import java.util.List;
import java.util.Set;

public final class TabsTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Tabs");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        Ui.requireOnly(compiler, parent, el, "Tab");
        List<MdxJsxElementFields> tabs = Ui.childTags(el, "Tab");
        if (tabs.isEmpty()) {
            parent.appendError(compiler, "Tabs needs at least one Tab", el);
            return;
        }
        ColorValue accent = Ui.or(Attrs.color(compiler, parent, el, "accent"), Ui.ACCENT);
        ColorValue line = Ui.or(Attrs.color(compiler, parent, el, "borderColor"), Ui.BORDER);
        ColorValue activeBackground = Ui.or(Attrs.color(compiler, parent, el, "activeBackground"), Ui.CURRENT);
        ColorValue hover = Ui.or(Attrs.color(compiler, parent, el, "hoverBackground"), Ui.HOVER);
        int start = Attrs.integer(compiler, parent, el, "selected", 1, 1) - 1;
        int key = PageState.key(el, "Tabs");
        int selected = Math.min(tabs.size() - 1, PageState.get(compiler, key, start));

        GmBox root = new GmBox();
        root.setFullWidth(true);
        root.setMarginTop(5);
        root.setMarginBottom(5);

        GmBox header = new GmBox();
        header.setDirection(GmBox.Direction.ROW);
        header.setFullWidth(true);
        header.setBorderBottom(Ui.line(line, 1));
        for (int i = 0; i < tabs.size(); i++) {
            MdxJsxElementFields tab = tabs.get(i);
            String title = Attrs.string(compiler, tab, "title");
            if (title == null) {
                parent.appendError(compiler, "Missing title attribute", tab);
                title = "Tab " + (i + 1);
            }
            boolean active = i == selected;
            GmBox button =
                    Ui.button(title, active ? TextStyle.builder().bold(true).build() : null, 3, 8);
            if (active) {
                button.setBackground(activeBackground);
                button.setBorderBottom(Ui.line(accent, 2));
            } else {
                button.setHoverBackground(hover);
                Ui.reloadOnClick(button, compiler.getPageId(), key, i);
            }
            header.append(button);
        }
        root.append(header);

        GmBox body = new GmBox();
        body.setFullWidth(true);
        body.setPaddingTop(4);
        body.setPaddingLeft(2);
        body.setPaddingRight(2);
        compiler.compileBlockContext(Ui.blocks(compiler, tabs.get(selected).children()), body);
        BoxAttrs.finishChildren(body);
        root.append(body);
        parent.append(root);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        for (MdxJsxElementFields tab : Ui.childTags(el, "Tab")) {
            String title = Attrs.string(tab, "title");
            if (title != null) {
                sink.appendText(tab, title);
            }
            indexer.indexContent(tab.children(), sink);
        }
    }
}
