package dev.rylex.gmaddons.client.tag;

import guideme.PageAnchor;
import guideme.color.ConstantColor;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.navigation.NavigationNode;
import guideme.style.TextAlignment;
import guideme.style.TextStyle;
import java.util.List;
import java.util.Set;

public final class PageNavTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("PageNav");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        List<NavigationNode> pages =
                Navigation.pagesInOrder(compiler.getPageCollection().getNavigationTree());
        int index = -1;
        for (int i = 0; i < pages.size(); i++) {
            if (compiler.getPageId().equals(pages.get(i).pageId())) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            parent.appendError(
                    compiler, "This page is not in the guide's navigation, so it has no previous or next page", el);
            return;
        }

        GmBox row = new GmBox();
        row.setDirection(GmBox.Direction.ROW);
        row.setJustify(GmBox.Justify.SPACE_BETWEEN);
        row.setGap(6);
        row.setFullWidth(true);
        row.setMarginTop(10);
        row.setMarginBottom(5);
        row.setBorderTop(Ui.line(Ui.BORDER, 1));
        row.setPaddingTop(6);
        BoxAttrs.apply(compiler, parent, el, row, true);

        if (index > 0) {
            row.append(link(pages.get(index - 1), "gmaddons.page_nav.previous", "\u25C0 ", "", TextAlignment.LEFT));
        } else {
            row.append(new GmBox());
        }
        if (index < pages.size() - 1) {
            row.append(link(pages.get(index + 1), "gmaddons.page_nav.next", "", " \u25B6", TextAlignment.RIGHT));
        }
        parent.append(row);
    }

    private static GmBox link(
            NavigationNode target, String labelKey, String before, String after, TextAlignment alignment) {
        GmBox box = new GmBox();
        box.setFullWidth(false);
        box.setWidth(new ValueParser.Length(48, true));
        box.setPadding(4);
        box.setBorder(Ui.line(Ui.BORDER, 1));
        box.setHoverBorderColor(Ui.ACCENT);
        box.setHoverBackground(new ConstantColor(0x14FFFFFF));
        box.modifyStyle(style -> style.alignment(alignment));
        box.append(Ui.text(
                Ui.translate(labelKey),
                TextStyle.builder()
                        .color(new ConstantColor(0xFF9AA0AD))
                        .fontScale(0.8f)
                        .build()));
        box.append(Ui.text(
                before + target.title() + after,
                TextStyle.builder().color(Ui.ACCENT).build()));
        box.setOnClick(Links.withSound(host -> host.navigateTo(PageAnchor.page(target.pageId()))));
        return box;
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {}
}
