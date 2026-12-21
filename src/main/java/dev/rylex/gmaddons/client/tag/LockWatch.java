package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.Gmaddons;
import guideme.internal.screen.GuideScreen;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Gmaddons.MOD_ID, value = Dist.CLIENT)
public final class LockWatch {
    private static final int CHECK_TICKS = 10;
    private static final Map<ResourceLocation, Set<Lock>> LOCKS_BY_PAGE = new HashMap<>();
    private static int ticks;

    private LockWatch() {}

    record Lock(ResourceLocation advancement, String stage) {}

    static void watch(ResourceLocation page, ResourceLocation advancement, String stage) {
        if (page != null) {
            LOCKS_BY_PAGE.computeIfAbsent(page, key -> new HashSet<>()).add(new Lock(advancement, stage));
        }
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        if (++ticks < CHECK_TICKS) {
            return;
        }
        ticks = 0;
        if (!(Minecraft.getInstance().screen instanceof GuideScreen screen)) {
            return;
        }
        ResourceLocation page = screen.getCurrentPageId();
        Set<Lock> locks = page == null ? null : LOCKS_BY_PAGE.get(page);
        if (locks == null || locks.isEmpty()) {
            return;
        }
        for (Lock lock : locks) {
            if (LockedTag.isUnlocked(lock.advancement(), lock.stage())) {
                LOCKS_BY_PAGE.remove(page);
                screen.reloadPage();
                return;
            }
        }
    }

    @SubscribeEvent
    static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        LOCKS_BY_PAGE.clear();
    }
}
