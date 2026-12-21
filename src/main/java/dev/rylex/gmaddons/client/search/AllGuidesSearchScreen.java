package dev.rylex.gmaddons.client.search;

import com.mojang.blaze3d.vertex.PoseStack;
import guideme.Guide;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.PageCollection;
import guideme.color.ConstantColor;
import guideme.color.SymbolicColor;
import guideme.compiler.ParsedGuidePage;
import guideme.document.DefaultStyles;
import guideme.document.LytRect;
import guideme.document.block.AlignItems;
import guideme.document.block.LytDocument;
import guideme.document.block.LytHBox;
import guideme.document.block.LytParagraph;
import guideme.document.flow.LytFlowBreak;
import guideme.document.flow.LytFlowLink;
import guideme.document.flow.LytFlowSpan;
import guideme.internal.GuideMEClient;
import guideme.internal.screen.DocumentScreen;
import guideme.internal.screen.GuideScreen;
import guideme.internal.search.GuideSearch;
import guideme.internal.util.Blitter;
import guideme.internal.util.NavigationUtil;
import guideme.render.GuiAssets;
import guideme.render.RenderContext;
import guideme.scene.LytItemImage;
import guideme.style.BorderStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

public final class AllGuidesSearchScreen extends DocumentScreen {
    private static final ResourceLocation BUTTONS =
            ResourceLocation.fromNamespaceAndPath("guideme", "textures/guide/buttons.png");
    private static final int RESEARCH_TICKS = 10;

    private final EditBox searchField;
    private final PageCollection fromGuide;
    private final Screen returnTo;
    private final LytDocument resultsDoc = new LytDocument();
    private final List<GuideSearch.SearchResult> results = new ArrayList<>();
    private final Map<String, String> guideNames = new HashMap<>();
    private TextLink thisGuide;
    private int ticks;

    public AllGuidesSearchScreen(String query, PageCollection fromGuide, Screen returnTo) {
        super(Component.translatable("gmaddons.search.title"));
        this.fromGuide = fromGuide;
        this.returnTo = returnTo;
        GuideMEClient.instance().getSearch().indexAll();
        searchField =
                new EditBox(Minecraft.getInstance().font, 16, 6, 0, 14, Component.translatable("gmaddons.search.hint"));
        searchField.setBordered(false);
        searchField.setHint(Component.translatable("gmaddons.search.hint")
                .withStyle(ChatFormatting.DARK_GRAY)
                .withStyle(ChatFormatting.ITALIC));
        searchField.setValue(query);
        searchField.setResponder(this::search);
        setInitialFocus(searchField);
    }

    @Override
    protected LytDocument getDocument() {
        return resultsDoc;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(searchField);
        if (returnTo != null) {
            thisGuide = new TextLink(0, 6, Component.translatable("gmaddons.search.this_guide"), this::backToGuide);
            addRenderableWidget(thisGuide);
        }
        searchField.setX(screenRect.x() + 16);
        int right = screenRect.right() - 2;
        if (thisGuide != null) {
            thisGuide.setX(right - thisGuide.getWidth());
            right = thisGuide.getX() - 6;
        }
        searchField.setWidth(right - searchField.getX());
        searchField.setCursorPosition(searchField.getCursorPosition());
        if (!screenRect.isEmpty()) {
            int left = screenRect.x();
            int documentTop = searchField.getY() + searchField.getHeight();
            setDocumentRect(
                    new LytRect(left, documentTop, screenRect.right() - left, screenRect.height() - getMarginBottom()));
            search(searchField.getValue());
        }
    }

    private void backToGuide() {
        String query = searchField.getValue();
        minecraft.setScreen(returnTo);
        returnTo.children().stream()
                .filter(EditBox.class::isInstance)
                .map(EditBox.class::cast)
                .findFirst()
                .ifPresent(field -> field.setValue(query));
    }

    @Override
    public void tick() {
        super.tick();
        if (++ticks % RESEARCH_TICKS == 0 && !searchField.getValue().isBlank()) {
            List<GuideSearch.SearchResult> fresh =
                    GuideMEClient.instance().getSearch().searchGuide(searchField.getValue(), null);
            if (!samePages(fresh, results)) {
                show(fresh);
            }
        }
    }

    private static boolean samePages(List<GuideSearch.SearchResult> a, List<GuideSearch.SearchResult> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!a.get(i).guideId().equals(b.get(i).guideId())
                    || !a.get(i).pageId().equals(b.get(i).pageId())) {
                return false;
            }
        }
        return true;
    }

    private void search(String query) {
        show(GuideMEClient.instance().getSearch().searchGuide(query, null));
    }

    private void show(List<GuideSearch.SearchResult> found) {
        results.clear();
        results.addAll(found);
        resultsDoc.clearContent();
        for (GuideSearch.SearchResult result : results) {
            Guide guide = Guides.getById(result.guideId());
            if (guide == null) {
                continue;
            }
            ParsedGuidePage page = guide.getParsedPage(result.pageId());
            if (page == null) {
                continue;
            }
            LytHBox row = new LytHBox();
            row.setFullWidth(true);
            row.setGap(5);
            row.setAlignItems(AlignItems.CENTER);
            LytItemImage image = new LytItemImage();
            NavigationUtil.NavIcon icon = NavigationUtil.createNavigationIcon(page);
            if (!icon.icon().isEmpty()) {
                image.setItem(icon.icon());
            }
            row.append(image);

            LytParagraph summary = new LytParagraph();
            LytFlowLink link = new LytFlowLink();
            link.appendText(result.pageTitle());
            link.setClickCallback(
                    ignored -> minecraft.setScreen(GuideScreen.openNew(guide, PageAnchor.page(page.getId()))));
            summary.append(link);
            LytFlowSpan guideName = new LytFlowSpan();
            guideName.appendText("  " + guideName(guide));
            guideName.modifyStyle(style -> style.color(SymbolicColor.BODY_TEXT).italic(true));
            summary.append(guideName);
            summary.append(new LytFlowBreak());
            summary.append(result.text());
            summary.setPaddingTop(2);
            summary.setPaddingBottom(2);
            row.append(summary);
            row.setBorderBottom(new BorderStyle(SymbolicColor.TABLE_BORDER, 1));
            resultsDoc.append(row);
        }
        updateDocumentLayout();
    }

    private String guideName(Guide guide) {
        return guideNames.computeIfAbsent(guide.getId().getNamespace(), namespace -> ModList.get()
                .getModContainerById(namespace)
                .map(container -> container.getModInfo())
                .map(IModInfo::getDisplayName)
                .orElse(namespace));
    }

    @Override
    protected void scaledRender(
            GuiGraphics guiGraphics, RenderContext context, int mouseX, int mouseY, float partialTick) {
        renderBlurredBackground(partialTick);
        context.fillIcon(screenRect, GuiAssets.GUIDE_BACKGROUND, SymbolicColor.GUIDE_SCREEN_BACKGROUND);
        Blitter.texture(BUTTONS, 64, 64)
                .src(48, 0, 16, 16)
                .dest(screenRect.x(), 2, 16, 16)
                .colorArgb(context.resolveColor(SymbolicColor.ICON_BUTTON_NORMAL))
                .blit(guiGraphics);
        LytRect documentRect = getDocumentRect();
        context.fillRect(documentRect, new ConstantColor(0x80333333));
        if (searchField.getValue().isEmpty()) {
            context.renderTextCenteredIn(
                    Component.translatable("guideme.guidebook.SearchNoQuery").getString(),
                    DefaultStyles.BODY_TEXT.mergeWith(DefaultStyles.BASE_STYLE),
                    documentRect);
        } else if (results.isEmpty()) {
            context.renderTextCenteredIn(
                    Component.translatable("guideme.guidebook.SearchNoResults").getString(),
                    DefaultStyles.BODY_TEXT.mergeWith(DefaultStyles.BASE_STYLE),
                    documentRect);
        } else {
            renderDocument(context);
        }
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 200.0F);
        context.fillRect(
                new LytRect(documentRect.x(), documentRect.y() - 1, screenRect.width(), 1),
                SymbolicColor.HEADER1_SEPARATOR);
        super.scaledRender(guiGraphics, context, mouseX, mouseY, partialTick);
        poseStack.popPose();
        renderDocumentTooltip(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override
    public void navigateTo(ResourceLocation pageId) {}

    @Override
    public void navigateTo(PageAnchor anchor) {}

    @Override
    public void reloadPage() {}

    @Override
    public PageCollection getGuide() {
        return fromGuide;
    }
}
