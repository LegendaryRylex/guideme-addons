package dev.rylex.gmaddons.client.nav;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.rylex.gmaddons.client.theme.Theme;
import dev.rylex.gmaddons.client.theme.ThemeState;
import dev.rylex.gmaddons.client.theme.ThemeStyle;
import guideme.Guide;
import guideme.document.LytRect;
import guideme.internal.GuideMEClient;
import guideme.internal.screen.GuideScreen;
import guideme.navigation.NavigationNode;
import guideme.navigation.NavigationTree;
import guideme.render.RenderContext;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public abstract class NavWidget extends AbstractWidget {
    protected final GuideScreen screen;
    protected final NavSettings settings;
    private final Map<String, NavLook> looks = new HashMap<>();
    private final Map<ResourceLocation, ResourceLocation> parents = new HashMap<>();
    private NavigationTree tree;
    protected NavLook look;

    protected NavWidget(GuideScreen screen, NavSettings settings) {
        super(0, 0, 0, 0, Component.literal("Navigation"));
        this.screen = screen;
        this.settings = settings;
    }

    public static NavWidget create(GuideScreen screen) {
        Theme theme = ThemeState.theme(screen.getGuide());
        if (!theme.styledNavigation()) {
            return null;
        }
        NavSettings settings = NavSettings.parse(theme.navigation());
        return settings.layout() == NavSettings.Layout.HEADER
                ? new HeaderNav(screen, settings)
                : new SidebarNav(screen, settings);
    }

    /** Returns the page area before GuideMe takes its scrollbar off it. */
    public final LytRect place(LytRect screenRect, int top, int height) {
        refreshLook();
        return layout(screenRect, top, height);
    }

    protected abstract LytRect layout(LytRect screenRect, int top, int height);

    public abstract boolean covers(double mouseX, double mouseY);

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return visible && covers(mouseX, mouseY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    @Override
    public void playDownSound(SoundManager handler) {}

    private void refreshLook() {
        Theme theme = ThemeState.theme(screen.getGuide());
        ResourceLocation pageId = screen.getCurrentPageId();
        ThemeStyle style = ThemeState.pageStyle(screen.getGuide(), pageId);
        String namespace = screen.getGuide() instanceof Guide guide
                ? guide.getDefaultNamespace()
                : pageId == null ? "minecraft" : pageId.getNamespace();
        look = looks.computeIfAbsent(
                style.name(),
                name -> NavLook.of(theme.navigation(), style.navigation(), name, screen.getGuide(), namespace));
    }

    protected final boolean treeChanged() {
        NavigationTree current = screen.getGuide().getNavigationTree();
        if (current == tree) {
            return false;
        }
        tree = current;
        parents.clear();
        for (NavigationNode root : tree.getRootNodes()) {
            indexParents(root);
        }
        return true;
    }

    protected final NavigationTree tree() {
        return tree;
    }

    private void indexParents(NavigationNode node) {
        for (NavigationNode child : node.children()) {
            if (child.pageId() != null && node.pageId() != null) {
                parents.put(child.pageId(), node.pageId());
            }
            indexParents(child);
        }
    }

    protected final boolean containsCurrent(NavigationNode node) {
        ResourceLocation target = node.pageId();
        if (target == null) {
            return false;
        }
        for (ResourceLocation step = screen.getCurrentPageId(); step != null; step = parents.get(step)) {
            if (step.equals(target)) {
                return true;
            }
        }
        return false;
    }

    protected final boolean isCurrent(NavigationNode node) {
        ResourceLocation current = screen.getCurrentPageId();
        return current != null && current.equals(node.pageId());
    }

    protected final void playClick() {
        Minecraft.getInstance()
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(GuideMEClient.GUIDE_CLICK_EVENT, 1.0F));
    }

    protected final void open(NavigationNode node) {
        playClick();
        if (node.hasPage() && node.pageId() != null) {
            screen.navigateTo(node.pageId());
        }
    }

    protected final Font font() {
        return Minecraft.getInstance().font;
    }

    protected final int lineHeight() {
        return Math.round(font().lineHeight * look.scale);
    }

    protected final Component label(String text) {
        return Component.literal(text).withStyle(look.style);
    }

    protected final int textWidth(String text) {
        return Math.round(font().width(label(text)) * look.scale);
    }

    protected final void drawText(GuiGraphics graphics, Component text, int x, int y, int color) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(look.scale, look.scale, 1);
        graphics.drawString(font(), text, 0, 0, color, false);
        pose.popPose();
    }

    protected final void drawLine(GuiGraphics graphics, FormattedCharSequence line, int x, int y, int color) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(look.scale, look.scale, 1);
        graphics.drawString(font(), line, 0, 0, color, false);
        pose.popPose();
    }

    protected final void drawIcon(RenderContext context, NavigationNode node, int x, int y) {
        ItemStack icon = node.iconFactory().get();
        if (!icon.isEmpty()) {
            context.renderItem(icon, x, y, 1, 8f, 8f);
        }
    }

    protected static boolean hasIcon(NavigationNode node) {
        return !node.iconFactory().get().isEmpty();
    }

    protected static boolean inside(LytRect rect, double x, double y) {
        return rect != null && x >= rect.x() && x < rect.right() && y >= rect.y() && y < rect.bottom();
    }
}
