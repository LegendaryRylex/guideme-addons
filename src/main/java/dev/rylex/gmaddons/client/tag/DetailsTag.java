package dev.rylex.gmaddons.client.tag;

import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;

public final class DetailsTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Details");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        String summary = Attrs.string(compiler, el, "summary");
        if (summary == null) {
            parent.appendError(compiler, "Missing summary attribute", el);
            return;
        }
        boolean startsOpen = Boolean.TRUE.equals(Attrs.flag(compiler, parent, el, "open"));
        int key = PageState.key(el, summary);
        boolean open = PageLocks.areIgnored(compiler) || PageState.get(compiler, key, startsOpen ? 1 : 0) == 1;
        DetailsBlock details = new DetailsBlock(summary, compiler.getPageId(), key, open);
        if (open) {
            compiler.compileBlockContext(el.children(), details.body());
        }
        details.setMarginTop(5);
        details.setMarginBottom(5);
        parent.append(details);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        String summary = Attrs.string(el, "summary");
        if (summary != null) {
            sink.appendText(el, summary);
        }
        indexer.indexContent(el.children(), sink);
    }
}
