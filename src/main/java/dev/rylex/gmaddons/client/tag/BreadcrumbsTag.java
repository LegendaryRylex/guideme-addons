package dev.rylex.gmaddons.client.tag;

import guideme.PageAnchor;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytParagraph;
import guideme.document.flow.LytFlowLink;
import guideme.document.flow.LytFlowSpan;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.navigation.NavigationNode;
import guideme.style.TextStyle;
import java.util.List;
import java.util.Set;

public final class BreadcrumbsTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Breadcrumbs");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        List<NavigationNode> path =
                Navigation.pathTo(compiler.getPageCollection().getNavigationTree(), compiler.getPageId());
        if (path.isEmpty()) {
            parent.appendError(compiler, "This page is not in the guide's navigation, so it has no breadcrumbs", el);
            return;
        }
        String separator = Attrs.string(compiler, el, "separator");
        if (separator == null) {
            separator = " \u203A ";
        }
        LytParagraph trail = Ui.text("");
        trail.setMarginTop(2);
        trail.setMarginBottom(5);
        trail.setStyle(TextStyle.builder().fontScale(0.9f).build());
        for (int i = 0; i < path.size(); i++) {
            NavigationNode node = path.get(i);
            boolean last = i == path.size() - 1;
            if (i > 0) {
                trail.appendText(separator);
            }
            if (last || !node.hasPage() || node.pageId() == null) {
                LytFlowSpan span = new LytFlowSpan();
                span.appendText(node.title());
                if (last) {
                    span.setStyle(TextStyle.builder().bold(true).build());
                }
                trail.append(span);
            } else {
                LytFlowLink link = new LytFlowLink();
                link.appendText(node.title());
                link.setPageLink(PageAnchor.page(node.pageId()));
                trail.append(link);
            }
        }
        parent.append(trail);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {}
}
