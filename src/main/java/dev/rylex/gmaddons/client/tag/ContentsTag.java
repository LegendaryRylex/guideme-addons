package dev.rylex.gmaddons.client.tag;

import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;

public final class ContentsTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Contents");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        int depth = Attrs.integer(compiler, parent, el, "depth", 3, 0);
        if (depth < 2 || depth > 6) {
            parent.appendError(compiler, "depth must be between 2 and 6", el);
            return;
        }
        ContentsBlock contents = new ContentsBlock(compiler.getPageId(), depth, Attrs.string(compiler, el, "title"));
        contents.setMarginTop(5);
        contents.setMarginBottom(5);
        parent.append(contents);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        String title = Attrs.string(el, "title");
        if (title != null) {
            sink.appendText(el, title);
        }
    }
}
