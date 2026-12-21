package dev.rylex.gmaddons.client.tag;

import guideme.document.LytRect;
import guideme.document.block.LytBox;
import guideme.layout.LayoutContext;
import guideme.render.RenderContext;
import guideme.style.BorderStyle;
import guideme.style.TextAlignment;
import guideme.style.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.joml.Vector2i;

final class GmTable extends LytBox {
    enum VAlign {
        TOP,
        MIDDLE,
        BOTTOM
    }

    record Cell(
            GmBox box,
            int row,
            int col,
            int rowSpan,
            int colSpan,
            VAlign valign,
            ValueParser.Length width,
            ValueParser.Length minWidth,
            ValueParser.Length maxWidth) {
        Cell(GmBox box, int row, int col, int rowSpan, int colSpan, VAlign valign, ValueParser.Length width) {
            this(box, row, col, rowSpan, colSpan, valign, width, null, null);
        }
    }

    private final List<Cell> cells = new ArrayList<>();
    private BorderStyle grid;
    private boolean stretch = true;
    private ValueParser.Length width;
    private boolean floating;
    private int measuredWidth = -1;
    boolean fillSlot;

    void setWidth(ValueParser.Length width, boolean floating) {
        this.width = width;
        this.floating = floating;
    }

    void setGrid(BorderStyle grid) {
        this.grid = grid;
    }

    void setStretch(boolean stretch) {
        this.stretch = stretch;
    }

    void addCell(Cell cell) {
        cells.add(cell);
        append(cell.box());
    }

    @Override
    protected LytRect computeBoxLayout(LayoutContext context, int x, int y, int availableWidth) {
        if (cells.isEmpty()) {
            return new LytRect(x, y, 0, 0);
        }
        int outer = availableWidth;
        if (fillSlot || (floating && availableWidth == measuredWidth)) {
            measuredWidth = -1;
        } else {
            if (width != null) {
                outer = Math.max(1, Math.min(availableWidth, width.resolve(availableWidth)));
            }
            measuredWidth = -2;
        }
        LytRect bounds = layoutGrid(context, x, y, outer);
        if (floating && measuredWidth == -2) {
            measuredWidth = bounds.width();
        }
        return bounds;
    }

    private LytRect layoutGrid(LayoutContext context, int x, int y, int availableWidth) {
        int line = grid != null ? grid.width() : 0;
        int columns = 0;
        int rows = 0;
        for (Cell cell : cells) {
            columns = Math.max(columns, cell.col() + cell.colSpan());
            rows = Math.max(rows, cell.row() + cell.rowSpan());
        }
        int usable = Math.max(columns, availableWidth - line * (columns + 1));

        int[] fixed = new int[columns];
        int[] natural = new int[columns];
        int[] min = new int[columns];
        int[] max = new int[columns];
        Arrays.fill(fixed, -1);
        Arrays.fill(min, 1);
        Arrays.fill(max, Integer.MAX_VALUE);
        for (Cell cell : cells) {
            if (cell.colSpan() == 1) {
                if (cell.minWidth() != null) {
                    min[cell.col()] = Math.max(min[cell.col()], cell.minWidth().resolve(usable));
                }
                if (cell.maxWidth() != null) {
                    max[cell.col()] = Math.min(max[cell.col()], cell.maxWidth().resolve(usable));
                }
            }
        }
        for (int c = 0; c < columns; c++) {
            max[c] = Math.max(min[c], max[c]);
        }
        List<int[]> spanning = new ArrayList<>();
        for (Cell cell : cells) {
            if (cell.colSpan() == 1 && cell.width() != null) {
                fixed[cell.col()] = Math.max(fixed[cell.col()], cell.width().resolve(usable));
                continue;
            }
            int measured = naturalWidth(context, cell.box(), x, y, usable);
            if (cell.colSpan() == 1) {
                natural[cell.col()] = Math.max(natural[cell.col()], measured);
            } else if (cell.width() == null) {
                spanning.add(new int[] {cell.col(), cell.colSpan(), measured});
            }
        }

        int[] widths = new int[columns];
        int fixedSum = 0;
        int autoSum = 0;
        int autoCount = 0;
        for (int c = 0; c < columns; c++) {
            if (fixed[c] >= 0) {
                widths[c] = clamp(fixed[c], min[c], max[c]);
                fixedSum += widths[c];
            } else {
                widths[c] = clamp(natural[c], min[c], max[c]);
                autoSum += widths[c];
                autoCount++;
            }
        }
        for (int[] span : spanning) {
            int have = line * (span[1] - 1);
            int lastAuto = -1;
            for (int c = span[0]; c < span[0] + span[1]; c++) {
                have += widths[c];
                if (fixed[c] < 0) {
                    lastAuto = c;
                }
            }
            if (lastAuto >= 0 && have < span[2]) {
                int grown = clamp(widths[lastAuto] + span[2] - have, min[lastAuto], max[lastAuto]);
                autoSum += grown - widths[lastAuto];
                widths[lastAuto] = grown;
            }
        }
        int room = usable - fixedSum;
        if (autoCount > 0 && (autoSum > room || (stretch && autoSum < room))) {
            fit(widths, fixed, min, max, Math.max(autoCount, room));
        }

        int[] colX = new int[columns + 1];
        colX[0] = line;
        for (int c = 0; c < columns; c++) {
            colX[c + 1] = colX[c] + widths[c] + line;
        }

        int[] heights = new int[rows];
        for (Cell cell : cells) {
            cell.box().setFullWidth(true);
            int h = cell.box()
                    .layout(context, x, y, spanWidth(colX, cell, line))
                    .height();
            if (cell.rowSpan() == 1) {
                heights[cell.row()] = Math.max(heights[cell.row()], h);
            }
        }
        for (Cell cell : cells) {
            if (cell.rowSpan() > 1) {
                int h = cell.box().getBounds().height();
                int have = line * (cell.rowSpan() - 1);
                for (int r = cell.row(); r < cell.row() + cell.rowSpan(); r++) {
                    have += heights[r];
                }
                if (h > have) {
                    heights[cell.row() + cell.rowSpan() - 1] += h - have;
                }
            }
        }
        int[] rowY = new int[rows + 1];
        rowY[0] = line;
        for (int r = 0; r < rows; r++) {
            rowY[r + 1] = rowY[r] + heights[r] + line;
        }

        for (Cell cell : cells) {
            int slotX = x + colX[cell.col()];
            int slotY = y + rowY[cell.row()];
            int slotWidth = spanWidth(colX, cell, line);
            int slotHeight = rowY[cell.row() + cell.rowSpan()] - line - rowY[cell.row()];
            LytRect placed = cell.box().layout(context, slotX, slotY, slotWidth);
            int space = Math.max(0, slotHeight - placed.height());
            int offset =
                    switch (cell.valign()) {
                        case TOP -> 0;
                        case MIDDLE -> space / 2;
                        case BOTTOM -> space;
                    };
            cell.box().setLayoutPos(new Vector2i(slotX, slotY + offset));
            cell.box().setPaintBounds(new LytRect(slotX, slotY, slotWidth, slotHeight));
        }
        return new LytRect(x, y, colX[columns], rowY[rows]);
    }

    private static void fit(int[] widths, int[] fixed, int[] min, int[] max, int target) {
        boolean[] frozen = new boolean[widths.length];
        for (int pass = 0; pass < widths.length; pass++) {
            int share = target;
            int freeSum = 0;
            int last = -1;
            for (int c = 0; c < widths.length; c++) {
                if (fixed[c] >= 0) {
                    continue;
                }
                if (frozen[c]) {
                    share -= widths[c];
                } else {
                    freeSum += widths[c];
                    last = c;
                }
            }
            if (last < 0) {
                return;
            }
            share = Math.max(1, share);
            int handed = 0;
            for (int c = 0; c < widths.length; c++) {
                if (fixed[c] < 0 && !frozen[c]) {
                    widths[c] = Math.max(1, Math.round(widths[c] * (float) share / Math.max(1, freeSum)));
                    handed += widths[c];
                }
            }
            widths[last] = Math.max(1, widths[last] + share - handed);
            boolean clamped = false;
            for (int c = 0; c < widths.length; c++) {
                if (fixed[c] < 0 && !frozen[c] && (widths[c] < min[c] || widths[c] > max[c])) {
                    widths[c] = clamp(widths[c], min[c], max[c]);
                    frozen[c] = true;
                    clamped = true;
                }
            }
            if (!clamped) {
                return;
            }
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int naturalWidth(LayoutContext context, GmBox box, int x, int y, int usable) {
        TextStyle style = box.getStyle();
        box.setStyle(style.toBuilder().alignment(TextAlignment.LEFT).build());
        box.setFullWidth(false);
        int measured = box.layout(context, x, y, usable).width();
        box.setStyle(style);
        return measured;
    }

    private static int spanWidth(int[] colX, Cell cell, int line) {
        return colX[cell.col() + cell.colSpan()] - line - colX[cell.col()];
    }

    @Override
    public void render(RenderContext context) {
        super.render(context);
        if (grid == null || grid.width() <= 0) {
            return;
        }
        int w = grid.width();
        for (Cell cell : cells) {
            LytRect slot = cell.box().getPaintBoundsOrBounds().expand(w);
            context.fillRect(slot.withHeight(w), grid.color());
            context.fillRect(new LytRect(slot.x(), slot.bottom() - w, slot.width(), w), grid.color());
            context.fillRect(slot.withWidth(w), grid.color());
            context.fillRect(new LytRect(slot.right() - w, slot.y(), w, slot.height()), grid.color());
        }
    }
}
