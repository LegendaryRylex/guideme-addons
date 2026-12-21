package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.client.look.Background;
import dev.rylex.gmaddons.client.look.RecipeLook;
import guideme.color.ColorValue;
import guideme.color.SymbolicColor;
import guideme.document.LytRect;
import guideme.document.block.AlignItems;
import guideme.document.block.LytBlock;
import guideme.document.block.LytVBox;
import guideme.document.interaction.GuideTooltip;
import guideme.document.interaction.InteractiveElement;
import guideme.layout.LayoutContext;
import guideme.layout.Layouts;
import guideme.render.RenderContext;
import guideme.style.BorderStyle;
import guideme.ui.GuideUiHost;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Vector2i;

class GmBox extends LytVBox implements InteractiveElement {
    enum Direction {
        COLUMN,
        ROW
    }

    enum Justify {
        START,
        CENTER,
        END,
        SPACE_BETWEEN,
        SPACE_AROUND
    }

    enum Align {
        START,
        CENTER,
        END
    }

    private final Background fill = new Background();
    private ColorValue hoverBackground;
    private ColorValue hoverBorderColor;
    private static final ColorValue PANEL_TEXT = SymbolicColor.CRAFTING_RECIPE_TYPE;
    private RecipeLook recipeLook;
    private boolean panel;
    private boolean fillSlot;
    private ValueParser.Length width;
    private ValueParser.Length maxWidth;
    private int grow;
    private boolean centered;
    private boolean pushedRight;
    private Direction direction = Direction.COLUMN;
    private Justify justify = Justify.START;
    private Align align = Align.START;
    private boolean wrap = true;
    private int rowGap = -1;
    private Consumer<GuideUiHost> onClick;
    private GuideTooltip tooltip;
    private LytRect paintBounds;
    private Boolean fullWidthSetting;
    private int minHeight;

    void setBackground(ColorValue background) {
        fill.setColor(background);
    }

    Background fill() {
        return fill;
    }

    void setHoverBackground(ColorValue hoverBackground) {
        this.hoverBackground = hoverBackground;
    }

    void setHoverBorderColor(ColorValue hoverBorderColor) {
        this.hoverBorderColor = hoverBorderColor;
    }

    void setPanel(boolean panel) {
        this.panel = panel;
        if (panel && getStyle().color() == null) {
            modifyStyle(style -> style.color(PANEL_TEXT));
        }
    }

    void setWidth(ValueParser.Length width) {
        this.width = width;
    }

    boolean hasWidth() {
        return width != null;
    }

    void setMaxWidth(ValueParser.Length maxWidth) {
        this.maxWidth = maxWidth;
    }

    void setGrow(int grow) {
        this.grow = Math.max(0, grow);
    }

    int getGrow() {
        return grow;
    }

    void setPushedRight(boolean pushedRight) {
        this.pushedRight = pushedRight;
    }

    void setCentered(boolean centered) {
        this.centered = centered;
    }

    void setDirection(Direction direction) {
        this.direction = direction;
    }

    boolean isRow() {
        return direction == Direction.ROW;
    }

    void setJustify(Justify justify) {
        this.justify = justify;
    }

    void setAlign(Align align) {
        this.align = align;
        setAlignItems(
                switch (align) {
                    case START -> AlignItems.START;
                    case CENTER -> AlignItems.CENTER;
                    case END -> AlignItems.END;
                });
    }

    void setWrap(boolean wrap) {
        this.wrap = wrap;
    }

    void setRowGap(int rowGap) {
        this.rowGap = rowGap;
    }

    void setOnClick(Consumer<GuideUiHost> onClick) {
        this.onClick = onClick;
    }

    void setTooltip(GuideTooltip tooltip) {
        this.tooltip = tooltip;
    }

    void setFullWidthSetting(Boolean fullWidthSetting) {
        this.fullWidthSetting = fullWidthSetting;
    }

    Boolean getFullWidthSetting() {
        return fullWidthSetting;
    }

    void setMinHeight(int minHeight) {
        this.minHeight = Math.max(0, minHeight);
    }

    void setPaintBounds(LytRect paintBounds) {
        this.paintBounds = paintBounds;
    }

    LytRect getPaintBoundsOrBounds() {
        return paintBounds != null ? paintBounds : getBounds();
    }

    boolean isHovered() {
        return HoverPoint.isOver(bounds);
    }

    @Override
    protected LytRect computeBoxLayout(LayoutContext context, int x, int y, int availableWidth) {
        paintBounds = null;
        int chrome = paddingLeft
                + paddingRight
                + getBorderLeft().width()
                + getBorderRight().width();
        int outer = availableWidth + chrome;
        int inner = availableWidth;
        if (width != null && !fillSlot) {
            inner = Math.min(inner, width.resolve(outer) - chrome);
        }
        if (maxWidth != null && !fillSlot) {
            inner = Math.min(inner, maxWidth.resolve(outer) - chrome);
        }
        inner = Math.max(1, inner);
        int left = centered ? x + (availableWidth - inner) / 2 : pushedRight ? x + availableWidth - inner : x;
        LytRect content = direction == Direction.ROW
                ? rowLayout(context, left, y, inner)
                : Layouts.verticalLayout(
                        context, children, left, y, inner, isFullWidth(), 0, 0, 0, 0, getGap(), getAlignItems());
        if (fillSlot || width != null || ((centered || pushedRight) && maxWidth != null)) {
            content = content.withWidth(inner);
        }
        int verticalChrome = paddingTop
                + paddingBottom
                + getBorderTop().width()
                + getBorderBottom().width();
        if (minHeight - verticalChrome > content.height()) {
            content = content.withHeight(minHeight - verticalChrome);
        }
        return content;
    }

    private LytRect rowLayout(LayoutContext context, int x, int y, int innerWidth) {
        List<LytBlock> kids = children;
        int count = kids.size();
        if (count == 0) {
            return new LytRect(x, y, isFullWidth() ? innerWidth : 0, 0);
        }
        int gap = getGap();
        int lineGap = rowGap >= 0 ? rowGap : gap;
        int[] basis = new int[count];
        int[] grows = new int[count];
        for (int i = 0; i < count; i++) {
            LytBlock child = kids.get(i);
            int margins = child.getMarginLeft() + child.getMarginRight();
            grows[i] = child instanceof GmBox box ? box.grow : 0;
            if (grows[i] > 0 && !(child instanceof GmBox box && box.hasWidth())) {
                basis[i] = 0;
            } else {
                basis[i] = child.layout(context, x, y, Math.max(1, innerWidth - margins))
                        .width();
            }
        }

        int cursorY = y;
        int contentWidth = 0;
        int start = 0;
        while (start < count) {
            int end = start;
            int used = 0;
            while (end < count) {
                LytBlock child = kids.get(end);
                int add = basis[end] + child.getMarginLeft() + child.getMarginRight() + (end > start ? gap : 0);
                if (wrap && end > start && used + add > innerWidth) {
                    break;
                }
                used += add;
                end++;
            }

            int[] widths = new int[count];
            int growSum = 0;
            for (int i = start; i < end; i++) {
                widths[i] = basis[i];
                growSum += grows[i];
            }
            int free = Math.max(0, innerWidth - used);
            if (growSum > 0) {
                int handed = 0;
                int lastGrow = -1;
                for (int i = start; i < end; i++) {
                    if (grows[i] > 0) {
                        int share = free * grows[i] / growSum;
                        widths[i] += share;
                        handed += share;
                        lastGrow = i;
                    }
                }
                widths[lastGrow] += free - handed;
                free = 0;
            }

            int items = end - start;
            int lead = 0;
            int extra = 0;
            switch (justify) {
                case CENTER -> lead = free / 2;
                case END -> lead = free;
                case SPACE_BETWEEN -> extra = items > 1 ? free / (items - 1) : 0;
                case SPACE_AROUND -> {
                    extra = free / items;
                    lead = extra / 2;
                }
                default -> {}
            }

            int cursorX = x + lead;
            int lineHeight = 0;
            int lineRight = x;
            for (int i = start; i < end; i++) {
                LytBlock child = kids.get(i);
                int childX = cursorX + child.getMarginLeft();
                GmBox slotted = child instanceof GmBox box ? box : null;
                GmTable table = child instanceof GmTable t ? t : null;
                if (slotted != null) {
                    slotted.fillSlot = true;
                }
                if (table != null) {
                    table.fillSlot = true;
                }
                LytRect placed = child.layout(context, childX, cursorY + child.getMarginTop(), Math.max(1, widths[i]));
                if (slotted != null) {
                    slotted.fillSlot = false;
                }
                if (table != null) {
                    table.fillSlot = false;
                }
                lineHeight = Math.max(lineHeight, placed.height() + child.getMarginTop() + child.getMarginBottom());
                lineRight = Math.max(lineRight, placed.right() + child.getMarginRight());
                cursorX = childX + Math.max(widths[i], placed.width()) + child.getMarginRight() + gap + extra;
            }
            for (int i = start; i < end; i++) {
                LytBlock child = kids.get(i);
                LytRect placed = child.getBounds();
                int space = lineHeight - placed.height() - child.getMarginTop() - child.getMarginBottom();
                int offset =
                        switch (align) {
                            case START -> 0;
                            case CENTER -> space / 2;
                            case END -> space;
                        };
                child.setLayoutPos(new Vector2i(placed.x(), cursorY + child.getMarginTop() + offset));
            }
            contentWidth = Math.max(contentWidth, lineRight - x);
            cursorY += lineHeight + lineGap;
            start = end;
        }
        int height = cursorY - lineGap - y;
        return new LytRect(
                x, y, isFullWidth() ? Math.max(innerWidth, contentWidth) : contentWidth, Math.max(0, height));
    }

    @Override
    protected void onLayoutMoved(int deltaX, int deltaY) {
        super.onLayoutMoved(deltaX, deltaY);
        if (paintBounds != null) {
            paintBounds = paintBounds.move(deltaX, deltaY);
        }
    }

    @Override
    public BorderStyle getBorderTop() {
        return hoverBorder(super.getBorderTop());
    }

    @Override
    public BorderStyle getBorderLeft() {
        return hoverBorder(super.getBorderLeft());
    }

    @Override
    public BorderStyle getBorderRight() {
        return hoverBorder(super.getBorderRight());
    }

    @Override
    public BorderStyle getBorderBottom() {
        return hoverBorder(super.getBorderBottom());
    }

    private BorderStyle hoverBorder(BorderStyle normal) {
        if (hoverBorderColor == null || normal.width() == 0 || bounds == null || !isHovered()) {
            return normal;
        }
        return new BorderStyle(hoverBorderColor, normal.width());
    }

    void setRecipeLook(RecipeLook recipeLook) {
        this.recipeLook = recipeLook;
    }

    @Override
    public void render(RenderContext context) {
        super.render(recipeLook == null ? context : recipeLook.wrap(context));
    }

    @Override
    public void renderBatch(RenderContext context, MultiBufferSource buffers) {
        if (recipeLook != null) {
            context = recipeLook.wrap(context);
        }
        LytRect area = paintBounds != null ? paintBounds : getBounds();
        if (panel) {
            context.renderPanel(area);
        }
        fill.paint(context, area, context.viewport());
        if (hoverBackground != null && isHovered()) {
            context.fillRect(area, hoverBackground);
        }
        super.renderBatch(context, buffers);
    }

    @Override
    public boolean mouseClicked(GuideUiHost screen, int x, int y, int button) {
        if (onClick != null && button == 0) {
            onClick.accept(screen);
            return true;
        }
        return false;
    }

    @Override
    public Optional<GuideTooltip> getTooltip(float x, float y) {
        return Optional.ofNullable(tooltip);
    }
}
