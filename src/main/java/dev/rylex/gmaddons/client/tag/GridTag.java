package dev.rylex.gmaddons.client.tag;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;

public final class GridTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Grid");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        GmGrid grid = new GmGrid();
        grid.setMarginTop(5);
        grid.setMarginBottom(5);
        boolean columnsSet = Attrs.string(compiler, el, "columns") != null;
        grid.setColumns(Attrs.integer(compiler, parent, el, "columns", 3, 1), columnsSet);
        grid.setMinWidth(Attrs.integer(compiler, parent, el, "minWidth", 0, 0));
        grid.setGap(Attrs.integer(compiler, parent, el, "gap", 6, 0));
        grid.setRowGap(Attrs.integer(compiler, parent, el, "rowGap", -1, 0));
        grid.setEqualHeight(!Boolean.FALSE.equals(Attrs.flag(compiler, parent, el, "equalHeight")));
        int[] margin = Attrs.edges(compiler, parent, el, "margin");
        if (margin != null) {
            grid.setMarginTop(margin[0]);
            grid.setMarginRight(margin[1]);
            grid.setMarginBottom(margin[2]);
            grid.setMarginLeft(margin[3]);
        }
        compiler.compileBlockContext(Ui.splitTags(el.children()), grid);
        parent.append(grid);
    }
}
