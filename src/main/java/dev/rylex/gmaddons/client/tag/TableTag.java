package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.TagCompiler;
import guideme.document.block.LytBlock;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytParagraph;
import guideme.document.flow.InlineBlockAlignment;
import guideme.document.flow.LytFlowInlineBlock;
import guideme.document.flow.LytFlowParent;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.mdx.model.MdxJsxFlowElement;
import guideme.libs.mdast.mdx.model.MdxJsxTextElement;
import guideme.style.BorderStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class TableTag implements TagCompiler {
    private static final String ROW = "TableRow";
    private static final String CELL = "TableCell";
    private static final int FLOAT_GAP = 5;

    private enum Side {
        NONE,
        LEFT,
        RIGHT
    }

    @Override
    public Set<String> getTagNames() {
        return Set.of("Table");
    }

    @Override
    public void compileBlockContext(PageCompiler compiler, LytBlockContainer parent, MdxJsxFlowElement el) {
        Side side = Attrs.choice(compiler, parent, el, "float", Side.class, Side.NONE);
        if (side == Side.NONE) {
            compile(compiler, parent, el, side);
            return;
        }
        compile(
                compiler,
                node -> {
                    if (node instanceof GmTable) {
                        LytParagraph paragraph = new LytParagraph();
                        paragraph.append(inline(node, side));
                        parent.append(paragraph);
                    } else {
                        parent.append(node);
                    }
                },
                el,
                side);
    }

    @Override
    public void compileFlowContext(PageCompiler compiler, LytFlowParent parent, MdxJsxTextElement el) {
        Side side = Attrs.choice(compiler, parent, el, "float", Side.class, Side.NONE);
        compile(compiler, node -> parent.append(inline(node, node instanceof GmTable ? side : Side.NONE)), el, side);
    }

    private static LytFlowInlineBlock inline(LytBlock block, Side side) {
        LytFlowInlineBlock inline = new LytFlowInlineBlock();
        inline.setBlock(block);
        inline.setAlignment(
                switch (side) {
                    case NONE -> InlineBlockAlignment.INLINE;
                    case LEFT -> InlineBlockAlignment.FLOAT_LEFT;
                    case RIGHT -> InlineBlockAlignment.FLOAT_RIGHT;
                });
        return inline;
    }

    private void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el, Side side) {
        Ui.requireOnly(compiler, parent, el, ROW);
        List<MdxJsxElementFields> rows = Ui.childTags(el, ROW);
        if (rows.isEmpty()) {
            parent.appendError(compiler, "Table needs at least one TableRow", el);
            return;
        }

        GmTable table = new GmTable();
        table.setMarginBottom(5);
        if (side == Side.LEFT) {
            table.setMarginRight(FLOAT_GAP);
        } else if (side == Side.RIGHT) {
            table.setMarginLeft(FLOAT_GAP);
        } else {
            table.setMarginTop(5);
        }
        BorderStyle grid = Attrs.border(compiler, parent, el, "border");
        table.setGrid(grid != null ? grid : Ui.line(Ui.BORDER, 1));
        ValueParser.Length width = Attrs.length(compiler, parent, el, "width");
        Boolean fullWidth = Attrs.flag(compiler, parent, el, "fullWidth");
        table.setWidth(width, side != Side.NONE);
        table.setStretch(width != null || (fullWidth != null ? fullWidth : side == Side.NONE));
        int cellPadding = Attrs.integer(compiler, parent, el, "cellPadding", 3, 0);

        List<boolean[]> taken = new ArrayList<>();
        for (int r = 0; r < rows.size(); r++) {
            MdxJsxElementFields row = rows.get(r);
            Ui.requireOnly(compiler, parent, row, CELL);
            boolean header = Boolean.TRUE.equals(Attrs.flag(compiler, parent, row, "header"));
            ColorValue rowBackground = Attrs.color(compiler, parent, row, "background");
            if (rowBackground == null && header) {
                rowBackground = Ui.CURRENT;
            }
            int col = 0;
            for (MdxJsxElementFields cellEl : Ui.childTags(row, CELL)) {
                while (isTaken(taken, r, col)) {
                    col++;
                }
                int colSpan = Attrs.integer(compiler, parent, cellEl, "colspan", 1, 1);
                int rowSpan = Math.min(Attrs.integer(compiler, parent, cellEl, "rowspan", 1, 1), rows.size() - r);
                for (int dr = 0; dr < rowSpan; dr++) {
                    for (int dc = 0; dc < colSpan; dc++) {
                        take(taken, r + dr, col + dc);
                    }
                }

                GmBox box = new GmBox();
                box.setPadding(cellPadding);
                BoxAttrs.apply(compiler, parent, cellEl, box, true);
                box.setWidth(null);
                box.setMaxWidth(null);
                if (Attrs.string(compiler, cellEl, "background") == null && rowBackground != null) {
                    box.setBackground(rowBackground);
                }
                if (header) {
                    box.modifyStyle(style -> style.bold(true));
                }
                compiler.compileBlockContext(Ui.blocks(compiler, cellEl.children()), box);
                BoxAttrs.finishChildren(box);
                GmTable.VAlign valign =
                        Attrs.choice(compiler, parent, cellEl, "valign", GmTable.VAlign.class, GmTable.VAlign.TOP);
                table.addCell(new GmTable.Cell(
                        box,
                        r,
                        col,
                        rowSpan,
                        colSpan,
                        valign,
                        Attrs.length(compiler, parent, cellEl, "width"),
                        Attrs.length(compiler, parent, cellEl, "minWidth"),
                        Attrs.length(compiler, parent, cellEl, "maxWidth")));
                col += colSpan;
            }
        }
        parent.append(table);
    }

    private static boolean isTaken(List<boolean[]> taken, int row, int col) {
        return row < taken.size() && col < taken.get(row).length && taken.get(row)[col];
    }

    private static void take(List<boolean[]> taken, int row, int col) {
        while (taken.size() <= row) {
            taken.add(new boolean[0]);
        }
        boolean[] cells = taken.get(row);
        if (cells.length <= col) {
            boolean[] grown = new boolean[col + 1];
            System.arraycopy(cells, 0, grown, 0, cells.length);
            taken.set(row, grown);
            cells = grown;
        }
        cells[col] = true;
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        for (MdxJsxElementFields row : Ui.childTags(el, ROW)) {
            for (MdxJsxElementFields cell : Ui.childTags(row, CELL)) {
                indexer.indexContent(cell.children(), sink);
            }
        }
    }
}
