package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.client.theme.ThemeState;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.mdx.model.MdxJsxFlowElement;
import guideme.libs.mdast.model.MdAstAnyContent;
import guideme.libs.mdast.model.MdAstRoot;
import java.util.Set;

public final class StyleTag extends BlockTagCompiler {
    private static final String NAME = "Style";

    public static String requested(MdAstRoot root) {
        for (MdAstAnyContent child : root.children()) {
            if (child instanceof MdxJsxFlowElement el && NAME.equals(el.name())) {
                return el.getAttributeString("name", null);
            }
        }
        return null;
    }

    @Override
    public Set<String> getTagNames() {
        return Set.of(NAME);
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        String name = el.getAttributeString("name", null);
        if (name == null) {
            parent.appendError(compiler, "Missing name attribute", el);
        } else if (!ThemeState.hasStyle(compiler, name)) {
            parent.appendError(compiler, "No style named \"" + name + "\" in theme.json", el);
        }
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {}
}
