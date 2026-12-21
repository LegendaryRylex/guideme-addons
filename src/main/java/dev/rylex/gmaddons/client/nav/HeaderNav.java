package dev.rylex.gmaddons.client.nav;

import guideme.color.ColorValue;
import guideme.document.LytRect;
import guideme.internal.screen.GuideScreen;
import guideme.navigation.NavigationNode;
import guideme.render.SimpleRenderContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Vector2f;

final class HeaderNav extends NavWidget {
    private static final int ITEM_PADDING = 8;
    private static final int MARKER = 8;
    private static final int ENTRY_PADDING = 6;
    private static final int INDENT = 10;
    private static final int MIN_MENU_WIDTH = 80;
    private static final long CLOSE_DELAY_MS = 250;

    private final List<Item> items = new ArrayList<>();
    private final List<Panel> chain = new ArrayList<>();
    private LytRect bar = new LytRect(0, 0, 0, 0);
    private LytRect screenArea = new LytRect(0, 0, 0, 0);
    private Item openItem;
    private long lastInside;
    private NavLook laidOutLook;

    HeaderNav(GuideScreen screen, NavSettings settings) {
        super(screen, settings);
    }

    @Override
    protected LytRect layout(LytRect screenRect, int top, int height) {
        boolean changed = treeChanged();
        int barHeight = lineHeight() + 10;
        LytRect newArea = new LytRect(screenRect.x(), 0, screenRect.width(), top + height);
        LytRect newBar = new LytRect(screenRect.x(), top, screenRect.width(), barHeight);
        if (changed || items.isEmpty() || look != laidOutLook || !newBar.equals(bar) || !newArea.equals(screenArea)) {
            screenArea = newArea;
            bar = newBar;
            laidOutLook = look;
            layoutItems();
            closeMenus();
        }
        setX(bar.x());
        setY(bar.y());
        setWidth(bar.width());
        setHeight(bar.height());
        return new LytRect(screenRect.x(), top + barHeight, screenRect.width(), height - barHeight);
    }

    private void layoutItems() {
        items.clear();
        List<NavigationNode> roots = tree().getRootNodes();
        int available = bar.width() - 8;
        List<Integer> widths = new ArrayList<>();
        int total = 0;
        for (NavigationNode root : roots) {
            int width = itemWidth(root.title(), !root.children().isEmpty());
            widths.add(width);
            total += width;
        }
        List<NavigationNode> overflow = new ArrayList<>();
        int used = 0;
        if (total <= available) {
            for (NavigationNode root : roots) {
                items.add(new Item(root, root.title(), List.of()));
            }
            used = total;
        } else {
            String moreTitle = I18n.get("gmaddons.nav.more");
            int moreWidth = itemWidth(moreTitle, true);
            for (int i = 0; i < roots.size(); i++) {
                if (overflow.isEmpty() && used + widths.get(i) <= available - moreWidth) {
                    items.add(new Item(roots.get(i), roots.get(i).title(), List.of()));
                    used += widths.get(i);
                } else {
                    overflow.add(roots.get(i));
                }
            }
            items.add(new Item(null, moreTitle, List.copyOf(overflow)));
            used += moreWidth;
        }
        int x =
                switch (settings.align()) {
                    case LEFT -> bar.x() + 4;
                    case CENTER -> bar.x() + (bar.width() - used) / 2;
                    case RIGHT -> bar.right() - 4 - used;
                };
        for (Item item : items) {
            int width = itemWidth(item.title, item.hasMenu());
            item.rect = new LytRect(x, bar.y(), width, bar.height());
            x += width;
        }
    }

    private int itemWidth(String title, boolean marker) {
        return textWidth(title) + ITEM_PADDING * 2 + (marker ? MARKER : 0);
    }

    @Override
    public boolean covers(double mouseX, double mouseY) {
        if (inside(bar, mouseX, mouseY)) {
            return true;
        }
        for (Panel panel : chain) {
            if (inside(panel.rect, mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    private void closeMenus() {
        chain.clear();
        openItem = null;
    }

    private void updateHover(int mouseX, int mouseY) {
        long now = Util.getMillis();
        Item hoveredItem = itemAt(mouseX, mouseY);
        if (hoveredItem != null) {
            lastInside = now;
            if (hoveredItem != openItem) {
                chain.clear();
                openItem = hoveredItem;
                List<Entry> entries = hoveredItem.entries(settings.submenus());
                if (!entries.isEmpty()) {
                    chain.add(panel(entries, hoveredItem.rect.x(), bar.bottom(), hoveredItem.rect.width(), null));
                }
            }
            return;
        }
        for (int i = chain.size() - 1; i >= 0; i--) {
            Panel panel = chain.get(i);
            if (!inside(panel.rect, mouseX, mouseY)) {
                continue;
            }
            lastInside = now;
            Entry entry = panel.entryAt(mouseY);
            if (entry != null && entry.fly) {
                boolean alreadyOpen = chain.size() > i + 1 && chain.get(i + 1).source == entry;
                if (!alreadyOpen) {
                    truncate(i + 1);
                    chain.add(flyout(panel, entry));
                }
            } else if (settings.submenus() == NavSettings.Submenus.FLYOUT) {
                truncate(i + 1);
            }
            return;
        }
        if (openItem != null && now - lastInside > CLOSE_DELAY_MS) {
            closeMenus();
        }
    }

    private void truncate(int size) {
        while (chain.size() > size) {
            chain.removeLast();
        }
    }

    private Panel flyout(Panel parent, Entry entry) {
        List<Entry> entries = new ArrayList<>();
        for (NavigationNode child : entry.node.children()) {
            entries.add(new Entry(child, 0, !child.children().isEmpty()));
        }
        int width = menuWidth(entries, 0);
        int x = parent.rect.right() - 1;
        if (x + width > screenArea.right()) {
            x = parent.rect.x() - width + 1;
        }
        int y = parent.rect.y() + 1 + entry.top - parent.scroll - 1;
        return panel(entries, x, y, 0, entry);
    }

    private Panel panel(List<Entry> entries, int x, int y, int minWidth, Entry source) {
        int width = Math.max(minWidth, menuWidth(entries, 0));
        int entryHeight = lineHeight() + ENTRY_PADDING;
        int contentHeight = 0;
        for (Entry entry : entries) {
            entry.top = contentHeight;
            entry.bottom = contentHeight + entryHeight;
            contentHeight = entry.bottom;
        }
        int bottomLimit = screenArea.bottom() - 4;
        int height = contentHeight + 2;
        if (y + height > bottomLimit && source != null) {
            y = Math.max(bar.bottom(), bottomLimit - height);
        }
        height = Math.max(entryHeight + 2, Math.min(height, bottomLimit - y));
        x = Mth.clamp(x, screenArea.x(), Math.max(screenArea.x(), screenArea.right() - width));
        return new Panel(entries, new LytRect(x, y, width, height), contentHeight, source);
    }

    private int menuWidth(List<Entry> entries, int minimum) {
        int width = Math.max(minimum, MIN_MENU_WIDTH);
        for (Entry entry : entries) {
            int needed = entry.textLeft() + textWidth(entry.node.title()) + ITEM_PADDING + (entry.fly ? MARKER : 0) + 2;
            width = Math.max(width, needed);
        }
        return Math.min(width, Math.max(MIN_MENU_WIDTH, screenArea.width() / 2));
    }

    private Item itemAt(double mouseX, double mouseY) {
        for (Item item : items) {
            if (inside(item.rect, mouseX, mouseY)) {
                return item;
            }
        }
        return null;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (look == null) {
            return;
        }
        if (treeChanged()) {
            layoutItems();
            closeMenus();
        }
        updateHover(mouseX, mouseY);
        SimpleRenderContext context = new SimpleRenderContext(graphics);
        if (look.background.isEmpty()) {
            context.fillRect(bar, NavLook.DEFAULT_HEADER);
        } else {
            look.background.paint(context, bar, bar);
        }
        context.fillRect(new LytRect(bar.x(), bar.bottom() - 1, bar.width(), 1), look.separator);
        int line = lineHeight();
        for (Item item : items) {
            boolean hovered = item == openItem || inside(item.rect, mouseX, mouseY);
            boolean current = item.node != null
                    ? containsCurrent(item.node)
                    : item.overflow.stream().anyMatch(this::containsCurrent);
            if (current) {
                context.fillRect(item.rect, look.currentBackground);
                context.fillRect(
                        new LytRect(item.rect.x(), item.rect.bottom() - 2, item.rect.width(), 2), look.hoverText);
            }
            if (hovered) {
                context.fillRect(item.rect, look.hoverBackground);
            }
            ColorValue color = hovered ? look.hoverText : current ? look.currentText : look.text;
            int argb = context.resolveColor(color);
            int textY = item.rect.y() + (item.rect.height() - line) / 2 + 1;
            drawText(graphics, label(item.title), item.rect.x() + ITEM_PADDING, textY, argb);
            if (item.hasMenu()) {
                float cx = item.rect.right() - ITEM_PADDING - 3f;
                float cy = item.rect.y() + item.rect.height() / 2f;
                context.fillTriangle(
                        new Vector2f(cx - 3, cy - 1.5f),
                        new Vector2f(cx, cy + 1.5f),
                        new Vector2f(cx + 3, cy - 1.5f),
                        color);
            }
        }
        for (Panel panel : chain) {
            graphics.nextStratum();
            renderPanel(graphics, context, panel, mouseX, mouseY);
        }
    }

    private void renderPanel(
            GuiGraphicsExtractor graphics, SimpleRenderContext context, Panel panel, int mouseX, int mouseY) {
        LytRect rect = panel.rect;
        context.fillRect(rect, look.menuBorder);
        LytRect inner = new LytRect(rect.x() + 1, rect.y() + 1, rect.width() - 2, rect.height() - 2);
        context.fillRect(inner, look.menuBackground);
        graphics.enableScissor(inner.x(), inner.y(), inner.right(), inner.bottom());
        Entry hovered = inside(panel.rect, mouseX, mouseY) ? panel.entryAt(mouseY) : null;
        int line = lineHeight();
        for (Entry entry : panel.entries) {
            int top = inner.y() + entry.top - panel.scroll;
            int height = entry.bottom - entry.top;
            if (top + height < inner.y() || top > inner.bottom()) {
                continue;
            }
            LytRect bounds = new LytRect(inner.x(), top, inner.width(), height);
            boolean open = chain.stream().anyMatch(other -> other.source == entry);
            boolean current = isCurrent(entry.node);
            if (current) {
                context.fillRect(bounds, look.currentBackground);
            }
            if (entry == hovered || open) {
                context.fillRect(bounds, look.hoverBackground);
            }
            ColorValue color = entry == hovered || open ? look.hoverText : current ? look.currentText : look.text;
            int textX = inner.x() + entry.textLeft();
            if (hasIcon(entry.node)) {
                drawIcon(context, entry.node, textX - 10, top + (height - 8) / 2);
            }
            drawText(
                    graphics,
                    label(entry.node.title()),
                    textX,
                    top + (height - line) / 2 + 1,
                    context.resolveColor(color));
            if (entry.fly) {
                float cx = inner.right() - ITEM_PADDING;
                float cy = top + height / 2f;
                context.fillTriangle(
                        new Vector2f(cx - 1.5f, cy - 3),
                        new Vector2f(cx - 1.5f, cy + 3),
                        new Vector2f(cx + 1.5f, cy),
                        color);
            }
        }
        graphics.disableScissor();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (!visible || !covers(mouseX, mouseY)) {
            if (openItem != null) {
                closeMenus();
            }
            return false;
        }
        if (button != 0) {
            return true;
        }
        for (int i = chain.size() - 1; i >= 0; i--) {
            Panel panel = chain.get(i);
            if (!inside(panel.rect, mouseX, mouseY)) {
                continue;
            }
            Entry entry = panel.entryAt(mouseY);
            if (entry != null && entry.node.hasPage()) {
                closeMenus();
                open(entry.node);
            }
            return true;
        }
        Item item = itemAt(mouseX, mouseY);
        if (item != null && item.node != null && item.node.hasPage()) {
            closeMenus();
            open(item.node);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (Panel panel : chain) {
            if (inside(panel.rect, mouseX, mouseY)) {
                int max = Math.max(0, panel.contentHeight + 2 - panel.rect.height());
                panel.scroll = Mth.clamp(panel.scroll - (int) Math.round(scrollY * 20), 0, max);
                truncate(chain.indexOf(panel) + 1);
                return true;
            }
        }
        return inside(bar, mouseX, mouseY);
    }

    private final class Item {
        private final NavigationNode node;
        private final String title;
        private final List<NavigationNode> overflow;
        private LytRect rect;

        private Item(NavigationNode node, String title, List<NavigationNode> overflow) {
            this.node = node;
            this.title = title;
            this.overflow = overflow;
        }

        private boolean hasMenu() {
            return node == null || !node.children().isEmpty();
        }

        private List<Entry> entries(NavSettings.Submenus submenus) {
            List<NavigationNode> nodes = node == null ? overflow : node.children();
            List<Entry> entries = new ArrayList<>();
            for (NavigationNode child : nodes) {
                add(entries, child, 0, submenus);
            }
            return entries;
        }

        private void add(List<Entry> entries, NavigationNode node, int depth, NavSettings.Submenus submenus) {
            boolean deeper = !node.children().isEmpty();
            if (submenus == NavSettings.Submenus.FLYOUT) {
                entries.add(new Entry(node, 0, deeper));
                return;
            }
            entries.add(new Entry(node, depth, false));
            for (NavigationNode child : node.children()) {
                add(entries, child, depth + 1, submenus);
            }
        }
    }

    private static final class Entry {
        private final NavigationNode node;
        private final int depth;
        private final boolean fly;
        private int top;
        private int bottom;

        private Entry(NavigationNode node, int depth, boolean fly) {
            this.node = node;
            this.depth = depth;
            this.fly = fly;
        }

        private int textLeft() {
            return ITEM_PADDING + depth * INDENT + (hasIcon(node) ? 10 : 0);
        }
    }

    private static final class Panel {
        private final List<Entry> entries;
        private final LytRect rect;
        private final int contentHeight;
        private final Entry source;
        private int scroll;

        private Panel(List<Entry> entries, LytRect rect, int contentHeight, Entry source) {
            this.entries = entries;
            this.rect = rect;
            this.contentHeight = contentHeight;
            this.source = source;
        }

        private Entry entryAt(double mouseY) {
            int y = (int) Math.floor(mouseY) - rect.y() - 1 + scroll;
            for (Entry entry : entries) {
                if (y >= entry.top && y < entry.bottom) {
                    return entry;
                }
            }
            return null;
        }
    }
}
