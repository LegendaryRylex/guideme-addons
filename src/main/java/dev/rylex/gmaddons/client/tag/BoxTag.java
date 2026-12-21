package dev.rylex.gmaddons.client.tag;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;

public final class BoxTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Box");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        GmBox box = new GmBox();
        BoxAttrs.apply(compiler, parent, el, box, true);
        compiler.compileBlockContext(Ui.blocks(compiler, el.children()), box);
        BoxAttrs.finishChildren(box);
        parent.append(box);
    }
}
