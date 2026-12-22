package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.Gmaddons;
import guideme.internal.screen.GuideScreen;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private static final Map<ResourceLocation, Map<Gate, List<ResourceLocation>>> LOCKS_BY_PAGE = new HashMap<>();
    private static int ticks;

    private LockWatch() {}

    static void watch(ResourceLocation page, Gate gate) {
        if (page != null) {
            LOCKS_BY_PAGE.computeIfAbsent(page, key -> new HashMap<>()).put(gate, LockedTag.missing(gate));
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
        Map<Gate, List<ResourceLocation>> locks = page == null ? null : LOCKS_BY_PAGE.get(page);
        if (locks == null || locks.isEmpty()) {
            return;
        }
        for (Map.Entry<Gate, List<ResourceLocation>> lock : locks.entrySet()) {
            Gate gate = lock.getKey();
            if (LockedTag.isUnlocked(gate) || !LockedTag.missing(gate).equals(lock.getValue())) {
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
