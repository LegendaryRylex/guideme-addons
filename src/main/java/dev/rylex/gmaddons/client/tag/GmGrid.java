package dev.rylex.gmaddons.client.tag;

import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.block.LytBox;
import guideme.layout.LayoutContext;

final class GmGrid extends LytBox {
    private int columns = 3;
    private boolean columnsSet;
    private int minWidth;
    private int gap = 6;
    private int rowGap = -1;
    private boolean equalHeight = true;

    void setColumns(int columns, boolean set) {
        this.columns = Math.max(1, columns);
        this.columnsSet = set;
    }

    void setMinWidth(int minWidth) {
        this.minWidth = Math.max(0, minWidth);
    }

    void setGap(int gap) {
        this.gap = Math.max(0, gap);
    }

    void setRowGap(int rowGap) {
        this.rowGap = rowGap;
    }

    void setEqualHeight(boolean equalHeight) {
        this.equalHeight = equalHeight;
    }

    @Override
    protected LytRect computeBoxLayout(LayoutContext context, int x, int y, int availableWidth) {
        int count = children.size();
        if (count == 0) {
            return new LytRect(x, y, availableWidth, 0);
        }
        int cols = columns;
        if (minWidth > 0) {
            int fit = Math.max(1, (availableWidth + gap) / (minWidth + gap));
            cols = columnsSet ? Math.min(columns, fit) : fit;
        }
        cols = Math.min(cols, count);
        int cellWidth = Math.max(1, (availableWidth - gap * (cols - 1)) / cols);
        int lineGap = rowGap >= 0 ? rowGap : gap;

        int cursorY = y;
        for (int start = 0; start < count; start += cols) {
            int end = Math.min(count, start + cols);
            int rowHeight = 0;
            for (int i = start; i < end; i++) {
                LytBlock child = children.get(i);
                if (child instanceof GmBox box) {
                    box.setMinHeight(0);
                    box.setFullWidth(true);
                }
                LytRect placed = place(context, child, x + (i - start) * (cellWidth + gap), cursorY, cellWidth);
                rowHeight = Math.max(rowHeight, placed.height() + child.getMarginTop() + child.getMarginBottom());
            }
            if (equalHeight) {
                for (int i = start; i < end; i++) {
                    LytBlock child = children.get(i);
                    if (child instanceof GmBox box) {
                        box.setMinHeight(rowHeight - child.getMarginTop() - child.getMarginBottom());
                        place(context, child, x + (i - start) * (cellWidth + gap), cursorY, cellWidth);
                    }
                }
            }
            cursorY += rowHeight + lineGap;
        }
        return new LytRect(x, y, availableWidth, Math.max(0, cursorY - lineGap - y));
    }

    private static LytRect place(LayoutContext context, LytBlock child, int x, int y, int width) {
        return child.layout(
                context,
                x + child.getMarginLeft(),
                y + child.getMarginTop(),
                Math.max(1, width - child.getMarginLeft() - child.getMarginRight()));
    }
}
