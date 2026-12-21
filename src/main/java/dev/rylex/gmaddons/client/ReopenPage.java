package dev.rylex.gmaddons.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.rylex.gmaddons.Gmaddons;
import guideme.Guide;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.internal.screen.DocumentScreen;
import guideme.internal.screen.GuideNavigation;
import guideme.internal.screen.GuideScreen;
import java.lang.reflect.Method;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

@EventBusSubscriber(modid = Gmaddons.MOD_ID, value = Dist.CLIENT)
public final class ReopenPage {
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Gmaddons.id("keys"));
    private static final KeyMapping KEY = new KeyMapping(
            "key.gmaddons.reopen_page",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY);

    private static Identifier guideId;
    private static Identifier pageId;
    private static int scrollY;
    private static Method setScroll;
    private static GuideScreen pendingScreen;
    private static int pendingScroll;
    private static boolean scrollUnavailable;

    private ReopenPage() {}

    @SubscribeEvent
    static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(KEY);
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof GuideScreen screen
                && screen != pendingScreen
                && screen.getGuide() instanceof Guide guide) {
            guideId = guide.getId();
            pageId = screen.getCurrentPageId();
            scrollY = screen.getDocumentViewport().y();
        }
        while (KEY.consumeClick()) {
            if (minecraft.screen == null) {
                reopen(minecraft);
            }
        }
    }

    private static void reopen(Minecraft minecraft) {
        Guide guide = guideId == null ? null : Guides.getById(guideId);
        if (guide == null || pageId == null) {
            if (minecraft.player != null) {
                minecraft.player.sendOverlayMessage(Component.translatable("gmaddons.reopen_page.none"));
            }
            return;
        }
        int scroll = scrollY;
        GuideNavigation.navigateTo(guide, PageAnchor.page(pageId));
        if (scroll > 0 && minecraft.screen instanceof GuideScreen screen && pageId.equals(screen.getCurrentPageId())) {
            pendingScreen = screen;
            pendingScroll = scroll;
        }
    }

    @SubscribeEvent
    static void onScreenRendered(ScreenEvent.Render.Post event) {
        if (pendingScreen != null && event.getScreen() == pendingScreen) {
            GuideScreen screen = pendingScreen;
            pendingScreen = null;
            scrollTo(screen, pendingScroll);
        } else if (pendingScreen != null && Minecraft.getInstance().screen != pendingScreen) {
            pendingScreen = null;
        }
    }

    private static void scrollTo(GuideScreen screen, int y) {
        if (scrollUnavailable) {
            return;
        }
        try {
            if (setScroll == null) {
                setScroll = DocumentScreen.class.getDeclaredMethod("setDocumentScrollY", int.class);
                setScroll.setAccessible(true);
            }
            setScroll.invoke(screen, y);
        } catch (ReflectiveOperationException | RuntimeException e) {
            scrollUnavailable = true;
            Gmaddons.LOGGER.warn("Reopening a guide page cannot restore its scroll position", e);
        }
    }
}
