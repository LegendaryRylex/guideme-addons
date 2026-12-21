package dev.rylex.gmaddons.compat.jei;

import dev.rylex.gmaddons.config.GmaddonsConfig;
import guideme.Guide;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.compiler.ParsedGuidePage;
import guideme.document.flow.LytFlowContent;
import guideme.document.flow.LytFlowSpan;
import guideme.document.flow.LytFlowText;
import guideme.internal.GuideMEClient;
import guideme.internal.search.GuideSearch;
import guideme.internal.util.NavigationUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.runtime.IIngredientListOverlay;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforgespi.language.IModInfo;

public final class JeiGuideSearch {
    private static final int ROW_HEIGHT = 22;
    private static final int HEADER_HEIGHT = 14;
    private static final long MIN_RESEARCH_MILLIS = 1000;
    private static final long MAX_RESEARCH_MILLIS = 8000;
    private static final int BACKGROUND = 0xF0101014;
    private static final int BORDER = 0xFF3C3C46;
    private static final int HOVER = 0x40FFFFFF;

    private static IJeiRuntime runtime;
    private static boolean listening;
    private static boolean indexed;
    private static String lastQuery = "";
    private static long lastSearch;
    private static long researchMillis = MIN_RESEARCH_MILLIS;
    private static int lastSignature;
    private static boolean unsupported;
    private static int scroll;
    private static final List<Row> rows = new ArrayList<>();
    private static final Map<String, String> guideNames = new HashMap<>();
    private static final Map<GridKey, ScreenRectangle> gridBySize = new HashMap<>();

    private JeiGuideSearch() {}

    private record Row(
            Guide guide, ParsedGuidePage page, ItemStack icon, String title, String guideName, String text) {}

    private record GridKey(Class<?> screen, int width, int height) {}

    @SuppressWarnings("removal")
    private static void rememberGrid(Screen screen) {
        try {
            IIngredientListOverlay overlay = runtime.getIngredientListOverlay();
            if (!overlay.isListDisplayed()) {
                return;
            }
            ScreenRectangle grid = overlay.getGridBounds();
            if (grid != null && grid.width() > 40 && grid.height() > 40) {
                GridKey key = new GridKey(screen.getClass(), screen.width, screen.height);
                if (!grid.equals(gridBySize.get(key))) {
                    gridBySize.put(key, grid);
                }
            }
        } catch (LinkageError ignored) {
        }
    }

    static void setRuntime(IJeiRuntime newRuntime) {
        runtime = newRuntime;
        rows.clear();
        lastQuery = "";
        if (newRuntime != null && !indexed && !GmaddonsConfig.jeiSearchPrefix().isEmpty()) {
            indexed = true;
            GuideMEClient.instance().getSearch().indexAll();
        }
        if (newRuntime != null && !listening) {
            listening = true;
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, JeiGuideSearch::onRender);
            NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, JeiGuideSearch::onClick);
            NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, JeiGuideSearch::onScroll);
        }
    }

    @SuppressWarnings("removal")
    private static String query() {
        if (runtime == null || unsupported) {
            return null;
        }
        String prefix = GmaddonsConfig.jeiSearchPrefix();
        if (prefix.isEmpty()) {
            return null;
        }
        String text;
        try {
            text = runtime.getIngredientFilter().getFilterText();
        } catch (LinkageError error) {
            unsupported = true;
            return null;
        }
        if (text == null || !text.startsWith(prefix)) {
            return null;
        }
        return text.substring(prefix.length()).trim();
    }

    private static ScreenRectangle area(Screen screen) {
        ScreenRectangle known = gridBySize.get(new GridKey(screen.getClass(), screen.width, screen.height));
        if (known != null) {
            return known;
        }
        if (screen instanceof AbstractContainerScreen<?> container) {
            int left = container.getGuiLeft() + container.getXSize() + 8;
            int width = screen.width - 8 - left;
            if (width > 60 && screen.height > 80) {
                return new ScreenRectangle(left, 24, width, screen.height - 48);
            }
        }
        return null;
    }

    private static void refresh(String query) {
        long now = System.currentTimeMillis();
        if (query.equals(lastQuery) && now - lastSearch < researchMillis) {
            return;
        }
        if (!indexed) {
            indexed = true;
            GuideMEClient.instance().getSearch().indexAll();
        }
        boolean sameQuery = query.equals(lastQuery);
        if (!sameQuery) {
            scroll = 0;
            researchMillis = MIN_RESEARCH_MILLIS;
            lastSignature = 0;
        }
        lastQuery = query;
        lastSearch = now;
        rows.clear();
        if (query.isEmpty()) {
            return;
        }
        for (GuideSearch.SearchResult result :
                GuideMEClient.instance().getSearch().searchGuide(query, null)) {
            Guide guide = Guides.getById(result.guideId());
            ParsedGuidePage page = guide == null ? null : guide.getParsedPage(result.pageId());
            if (page == null) {
                continue;
            }
            StringBuilder text = new StringBuilder();
            collectText(result.text(), text);
            rows.add(new Row(
                    guide,
                    page,
                    NavigationUtil.createNavigationIcon(page).icon(),
                    result.pageTitle(),
                    guideName(guide),
                    text.toString().strip()));
        }
        int signature = rows.stream()
                .map(row -> row.guide().getId() + "|" + row.page().getId())
                .toList()
                .hashCode();
        if (sameQuery && signature == lastSignature) {
            researchMillis = Math.min(researchMillis * 2, MAX_RESEARCH_MILLIS);
        } else {
            researchMillis = MIN_RESEARCH_MILLIS;
        }
        lastSignature = signature;
    }

    private static void collectText(LytFlowContent content, StringBuilder out) {
        if (content instanceof LytFlowText text) {
            out.append(text.getText());
        } else if (content instanceof LytFlowSpan span) {
            for (LytFlowContent child : span.getChildren()) {
                collectText(child, out);
            }
        }
    }

    private static String guideName(Guide guide) {
        return guideNames.computeIfAbsent(guide.getId().getNamespace(), namespace -> ModList.get()
                .getModContainerById(namespace)
                .map(container -> container.getModInfo())
                .map(IModInfo::getDisplayName)
                .orElse(namespace));
    }

    private static int visibleRows(ScreenRectangle area) {
        return Math.max(1, (area.height() - HEADER_HEIGHT - 4) / ROW_HEIGHT);
    }

    private static void onRender(ScreenEvent.Render.Post event) {
        String query = query();
        if (query == null) {
            if (runtime != null) {
                rememberGrid(event.getScreen());
            }
            return;
        }
        ScreenRectangle area = area(event.getScreen());
        if (area == null) {
            return;
        }
        refresh(query);
        GuiGraphics graphics = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;
        int mouseX = event.getMouseX();
        int mouseY = event.getMouseY();
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        int x = area.left();
        int y = area.top();
        int right = area.right();
        graphics.fill(x - 2, y - 2, right + 2, area.bottom() + 2, BORDER);
        graphics.fill(x - 1, y - 1, right + 1, area.bottom() + 1, BACKGROUND);

        Component header = query.isEmpty()
                ? Component.translatable("gmaddons.jei.type")
                : rows.isEmpty()
                        ? Component.translatable("gmaddons.jei.none")
                        : Component.translatable("gmaddons.jei.header", rows.size());
        graphics.drawString(font, header, x + 3, y + 3, 0xFFA0A0A0, false);

        int visible = visibleRows(area);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, rows.size() - visible)));
        Row hovered = null;
        int rowY = y + HEADER_HEIGHT;
        for (int i = scroll; i < rows.size() && i < scroll + visible; i++) {
            Row row = rows.get(i);
            boolean over = mouseX >= x && mouseX < right && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (over) {
                graphics.fill(x, rowY, right, rowY + ROW_HEIGHT, HOVER);
                hovered = row;
            }
            if (!row.icon().isEmpty()) {
                graphics.renderItem(row.icon(), x + 2, rowY + 3);
            }
            int textX = x + 22;
            int textWidth = right - textX - 2;
            graphics.drawString(font, clip(font, row.title(), textWidth), textX, rowY + 2, 0xFFFFFFFF, false);
            graphics.drawString(font, clip(font, row.guideName(), textWidth), textX, rowY + 12, 0xFF8A8A8A, false);
            rowY += ROW_HEIGHT;
        }
        if (rows.size() > visible) {
            String more = (scroll + 1) + "-" + Math.min(rows.size(), scroll + visible) + " / " + rows.size();
            graphics.drawString(font, more, right - font.width(more) - 3, y + 3, 0xFF6A6A6A, false);
        }
        graphics.pose().popPose();

        if (hovered != null) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            lines.add(Component.literal(hovered.title()).getVisualOrderText());
            lines.add(Component.literal(hovered.guideName())
                    .withStyle(ChatFormatting.GRAY)
                    .getVisualOrderText());
            if (!hovered.text().isEmpty()) {
                lines.addAll(font.split(Component.literal(hovered.text()).withStyle(ChatFormatting.GRAY), 200));
            }
            lines.add(Component.translatable("gmaddons.jei.open")
                    .withStyle(ChatFormatting.YELLOW)
                    .getVisualOrderText());
            graphics.renderTooltip(font, lines, mouseX, mouseY);
        }
    }

    private static String clip(Font font, String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width("..."))) + "...";
    }

    private static void onClick(ScreenEvent.MouseButtonPressed.Pre event) {
        String query = query();
        if (query == null) {
            return;
        }
        ScreenRectangle area = area(event.getScreen());
        if (area == null || !area.containsPoint((int) event.getMouseX(), (int) event.getMouseY())) {
            return;
        }
        event.setCanceled(true);
        int index = scroll + ((int) event.getMouseY() - area.top() - HEADER_HEIGHT) / ROW_HEIGHT;
        if (event.getButton() != 0
                || event.getMouseY() < area.top() + HEADER_HEIGHT
                || index >= rows.size()
                || index >= scroll + visibleRows(area)) {
            return;
        }
        Row row = rows.get(index);
        GuideMEClient.openGuideAtAnchor(row.guide(), PageAnchor.page(row.page().getId()));
    }

    private static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        String query = query();
        if (query == null) {
            return;
        }
        ScreenRectangle area = area(event.getScreen());
        if (area == null || !area.containsPoint((int) event.getMouseX(), (int) event.getMouseY())) {
            return;
        }
        event.setCanceled(true);
        scroll -= (int) Math.signum(event.getScrollDeltaY());
    }
}
