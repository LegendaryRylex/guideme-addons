package dev.rylex.gmaddons.client.nav;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.document.LytRect;
import guideme.internal.screen.GuideScreen;
import guideme.navigation.NavigationNode;
import guideme.render.GuiAssets;
import guideme.render.GuiSprite;
import guideme.render.SimpleRenderContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Vector2f;

final class SidebarNav extends NavWidget {
    private static final int STRIP = 15;
    private static final int ROOM_FOR_PAGE = 420;
    private static final int INDENT = 10;
    private static final int CHEVRON = 8;
    private static final GuiSprite CHEVRON_COLLAPSED = GuiAssets.sprite("nav_chevron_collapsed");
    private static final GuiSprite CHEVRON_EXPANDED = GuiAssets.sprite("nav_chevron_expanded");
    private static final ColorValue FLOATING_TOP = new ConstantColor(0xFF000000);
    private static final ColorValue FLOATING_BOTTOM = new ConstantColor(0xE0000000);
    private static final ColorValue ARROW = new ConstantColor(0xFFEEEEEE);

    private final List<Row> rows = new ArrayList<>();
    private boolean pinned;
    private boolean expanded;
    private int scroll;
    private int contentHeight;
    private Identifier revealed;

    SidebarNav(GuideScreen screen, NavSettings settings) {
        super(screen, settings);
    }

    @Override
    protected LytRect layout(LytRect screenRect, int top, int height) {
        pinned = screenRect.width() >= settings.width() + ROOM_FOR_PAGE;
        setX(screenRect.x());
        setY(top);
        setHeight(height);
        setWidth(pinned || expanded ? settings.width() : STRIP);
        layoutRows();
        int left = screenRect.x() + (pinned ? settings.width() : STRIP);
        return new LytRect(left, top, screenRect.right() - left, height);
    }

    @Override
    public boolean covers(double mouseX, double mouseY) {
        return inside(new LytRect(getX(), getY(), getWidth(), getHeight()), mouseX, mouseY);
    }

    private boolean showsRows() {
        return pinned || expanded;
    }

    private void rebuild() {
        rows.clear();
        revealed = null;
        for (NavigationNode root : tree().getRootNodes()) {
            addRow(root, null);
        }
    }

    private void addRow(NavigationNode node, Row parent) {
        Row row = new Row(node, parent);
        rows.add(row);
        if (row.levelsBelow > 0) {
            for (NavigationNode child : node.children()) {
                addRow(child, row);
            }
        }
    }

    private void layoutRows() {
        if (look == null) {
            return;
        }
        if (treeChanged()) {
            rebuild();
        }
        int y = 0;
        int line = lineHeight();
        for (Row row : rows) {
            if (!row.visible()) {
                continue;
            }
            int textLeft = row.textLeft();
            int available = Math.max(10, Math.round((settings.width() - textLeft - 4) / look.scale));
            row.lines = font().split(label(row.node.title()), available);
            row.top = y;
            row.bottom = y + Math.max(1, row.lines.size()) * line + 3;
            y = row.bottom;
        }
        contentHeight = y;
        clampScroll();
    }

    private void clampScroll() {
        scroll = Mth.clamp(scroll, 0, Math.max(0, contentHeight - getHeight()));
    }

    private void reveal(Identifier pageId) {
        Row target = null;
        for (Row row : rows) {
            if (Objects.equals(pageId, row.node.pageId())) {
                target = row;
                break;
            }
        }
        if (target == null) {
            return;
        }
        for (Row ancestor = target.parent; ancestor != null; ancestor = ancestor.parent) {
            ancestor.open = true;
        }
        layoutRows();
        if (target.top < scroll || target.bottom > scroll + getHeight()) {
            scroll = target.top - getHeight() / 2;
            clampScroll();
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (look == null) {
            return;
        }
        if (treeChanged()) {
            rebuild();
            layoutRows();
        }
        Identifier current = screen.getCurrentPageId();
        if (!Objects.equals(current, revealed)) {
            revealed = current;
            reveal(current);
        }
        if (!pinned) {
            boolean over = covers(mouseX, mouseY);
            if (over != expanded) {
                expanded = over;
                setWidth(expanded ? settings.width() : STRIP);
            }
        }
        SimpleRenderContext context = new SimpleRenderContext(graphics);
        LytRect area = new LytRect(getX(), getY(), getWidth(), getHeight());
        if (!look.background.isEmpty()) {
            look.background.paint(context, area, area);
        } else if (!pinned) {
            context.fillGradientVertical(area, FLOATING_TOP, FLOATING_BOTTOM);
        }
        if (!showsRows()) {
            float middle = getY() + getHeight() / 2f;
            context.fillTriangle(
                    new Vector2f(getX() + STRIP - 4, middle),
                    new Vector2f(getX() + 4, middle - 5),
                    new Vector2f(getX() + 4, middle + 5),
                    ARROW);
            return;
        }
        graphics.enableScissor(getX(), getY(), getX() + getWidth(), getY() + getHeight());
        Row hovered = rowAt(mouseX, mouseY);
        int line = lineHeight();
        for (Row row : rows) {
            if (!row.visible()) {
                continue;
            }
            int top = getY() + row.top - scroll;
            int bottom = getY() + row.bottom - scroll;
            if (bottom < getY() || top > getY() + getHeight()) {
                continue;
            }
            LytRect bounds = new LytRect(
                    getX() + row.depth * INDENT, top, Math.max(0, getWidth() - row.depth * INDENT), bottom - top);
            boolean currentRow = isCurrent(row.node);
            if (row == hovered) {
                context.fillRect(bounds, look.hoverBackground);
            }
            if (currentRow) {
                context.fillRect(bounds, look.currentBackground);
            }
            ColorValue color = row == hovered ? look.hoverText : currentRow ? look.currentText : look.text;
            int argb = context.resolveColor(color);
            int textX = getX() + row.textLeft();
            int y = top + 2;
            for (FormattedCharSequence text : row.lines) {
                drawLine(graphics, text, textX, y, argb);
                y += line;
            }
            if (row.hasChildren) {
                int chevronX = bounds.x() + (row.open ? 3 : 5);
                context.drawIcon(
                        chevronX, top + (row.open ? 3 : 1), row.open ? CHEVRON_EXPANDED : CHEVRON_COLLAPSED, color);
            }
            if (hasIcon(row.node)) {
                drawIcon(context, row.node, textX - 10, top + 2);
            }
        }
        graphics.disableScissor();
    }

    private Row rowAt(double mouseX, double mouseY) {
        if (!showsRows() || !covers(mouseX, mouseY)) {
            return null;
        }
        int y = (int) Math.floor(mouseY) - getY() + scroll;
        for (Row row : rows) {
            if (row.visible() && y >= row.top && y < row.bottom) {
                return row;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (!visible || !covers(mouseX, mouseY)) {
            return false;
        }
        Row row = rowAt(mouseX, mouseY);
        if (row == null || button != 0) {
            return true;
        }
        int x = (int) Math.floor(mouseX) - getX();
        boolean onChevron = row.hasChildren && x < row.depth * INDENT + CHEVRON + 4;
        if (onChevron || !row.node.hasPage()) {
            row.open = !row.open;
            layoutRows();
            playClick();
            return true;
        }
        if (row.hasChildren && !row.open) {
            row.open = true;
            layoutRows();
        }
        open(row.node);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!showsRows() || !covers(mouseX, mouseY)) {
            return false;
        }
        scroll -= (int) Math.round(scrollY * 20);
        clampScroll();
        return true;
    }

    private final class Row {
        private final NavigationNode node;
        private final Row parent;
        private final int depth;
        private final int levelsBelow;
        private final boolean hasChildren;
        private boolean open;
        private List<FormattedCharSequence> lines = List.of();
        private int top;
        private int bottom;

        private Row(NavigationNode node, Row parent) {
            this.node = node;
            this.parent = parent;
            this.depth = parent == null ? 0 : parent.depth + 1;
            if (node.maxDepth() != null) {
                this.levelsBelow = node.maxDepth();
            } else {
                this.levelsBelow = parent == null ? 1 : parent.levelsBelow - 1;
            }
            this.hasChildren = levelsBelow > 0 && !node.children().isEmpty();
        }

        private int textLeft() {
            return depth * INDENT + CHEVRON + 5 + (hasIcon(node) ? 10 : 0);
        }

        private boolean visible() {
            for (Row ancestor = parent; ancestor != null; ancestor = ancestor.parent) {
                if (!ancestor.open) {
                    return false;
                }
            }
            return true;
        }
    }
}
