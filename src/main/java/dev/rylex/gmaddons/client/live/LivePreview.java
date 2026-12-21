package dev.rylex.gmaddons.client.live;

import dev.rylex.gmaddons.Gmaddons;
import dev.rylex.gmaddons.client.nav.NavigationHost;
import dev.rylex.gmaddons.config.GmaddonsConfig;
import guideme.Guide;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.compiler.ParsedGuidePage;
import guideme.internal.MutableGuide;
import guideme.internal.screen.GuideScreen;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@EventBusSubscriber(modid = Gmaddons.MOD_ID, value = Dist.CLIENT)
public final class LivePreview {
    private static final int INTERVAL_TICKS = 20;
    private static final String FOLDER_PACK_PREFIX = "file/";
    private static final Map<ResourceLocation, Live> LIVE = new HashMap<>();
    private static final Map<ResourceLocation, Optional<Path>> FOLDERS = new HashMap<>();
    private static final Set<ResourceLocation> REPLACED = new HashSet<>();
    private static final SystemToast.SystemToastId TOAST = new SystemToast.SystemToastId();

    private static volatile boolean configChanged = true;
    private static volatile boolean resourcesReloaded;
    private static GuideInternals internals;
    private static boolean unavailable;
    private static int countdown;
    private static Boolean announcedOn;
    private static int announcedCount;

    private LivePreview() {}

    private record Live(MutableGuide guide, Path folder) {}

    @SubscribeEvent
    static void onConfigLoading(ModConfigEvent.Loading event) {
        onConfig(event.getConfig());
    }

    @SubscribeEvent
    static void onConfigReloading(ModConfigEvent.Reloading event) {
        onConfig(event.getConfig());
    }

    private static void onConfig(ModConfig config) {
        if (config.getSpec() == GmaddonsConfig.CLIENT_SPEC) {
            configChanged = true;
        }
    }

    @SubscribeEvent
    static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> resourcesReloaded = true);
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        AssetWatch.takeChanges(LivePreview::assetsChanged);
        if (unavailable || (!configChanged && !resourcesReloaded && --countdown > 0)) {
            return;
        }
        countdown = INTERVAL_TICKS;
        if (configChanged || resourcesReloaded) {
            configChanged = false;
            resourcesReloaded = false;
            FOLDERS.clear();
        }
        boolean enabled = GmaddonsConfig.livePreview();
        if (!enabled && LIVE.isEmpty()) {
            announce(false);
            return;
        }
        GuideInternals access = internals();
        if (access == null) {
            return;
        }
        try {
            reconcile(access, enabled);
            announce(enabled);
        } catch (RuntimeException | LinkageError e) {
            unavailable = true;
            Gmaddons.LOGGER.warn("Live preview stopped after an error", e);
        }
    }

    private static GuideInternals internals() {
        if (internals == null && !unavailable) {
            try {
                internals = new GuideInternals();
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                unavailable = true;
                Gmaddons.LOGGER.warn("Live preview is off: this GuideMe version does not match what it expects", e);
            }
        }
        return internals;
    }

    private static void reconcile(GuideInternals access, boolean enabled) {
        Map<ResourceLocation, MutableGuide> guides = new HashMap<>();
        for (Guide guide : Guides.getAll()) {
            if (guide instanceof MutableGuide mutable) {
                guides.put(mutable.getId(), mutable);
            }
        }
        Iterator<Map.Entry<ResourceLocation, Live>> entries = LIVE.entrySet().iterator();
        while (entries.hasNext()) {
            Live live = entries.next().getValue();
            MutableGuide current = guides.get(live.guide().getId());
            if (current != live.guide()) {
                access.closeWatcher(live.guide());
                AssetWatch.unwatch(live.guide().getId());
                entries.remove();
                if (current != null) {
                    REPLACED.add(current.getId());
                }
            }
        }
        for (MutableGuide guide : guides.values()) {
            try {
                reconcile(access, guide, enabled);
            } catch (RuntimeException | LinkageError e) {
                FOLDERS.put(guide.getId(), Optional.empty());
                Gmaddons.LOGGER.warn("Live preview failed for guide {}", guide.getId(), e);
            }
        }
        REPLACED.removeIf(id -> !guides.containsKey(id) || showLatest(access, guides.get(id)));
    }

    private static void reconcile(GuideInternals access, MutableGuide guide, boolean enabled) {
        Live live = LIVE.get(guide.getId());
        Path wanted = enabled
                ? FOLDERS.computeIfAbsent(guide.getId(), id -> find(guide)).orElse(null)
                : null;
        if (live == null) {
            if (wanted != null && guide.getDevelopmentSourceFolder() == null) {
                start(access, guide, wanted);
            }
        } else if (wanted == null) {
            stop(access, guide);
        } else if (!wanted.equals(live.folder())) {
            stop(access, guide);
            start(access, guide, wanted);
        }
    }

    private static void start(GuideInternals access, MutableGuide guide, Path folder) {
        try {
            access.setSource(guide, folder, guide.getDefaultNamespace());
            guide.watchDevelopmentSources();
            loadPages(access, guide);
        } catch (RuntimeException | LinkageError e) {
            FOLDERS.put(guide.getId(), Optional.empty());
            access.closeWatcher(guide);
            access.clearSource(guide);
            rebuildQuietly(access, guide);
            Gmaddons.LOGGER.warn("Live preview could not watch {} for guide {}", folder, guide.getId(), e);
            return;
        }
        LIVE.put(guide.getId(), new Live(guide, folder));
        AssetWatch.watch(guide.getId(), folder);
        Gmaddons.LOGGER.info("Live preview on for guide {} from {}", guide.getId(), folder);
        showLatest(access, guide);
    }

    private static void stop(GuideInternals access, MutableGuide guide) {
        LIVE.remove(guide.getId());
        AssetWatch.unwatch(guide.getId());
        access.closeWatcher(guide);
        access.clearSource(guide);
        rebuildQuietly(access, guide);
        Gmaddons.LOGGER.info("Live preview off for guide {}", guide.getId());
        showLatest(access, guide);
    }

    private static void loadPages(GuideInternals access, MutableGuide guide) {
        Map<ResourceLocation, ParsedGuidePage> pages = access.pages(guide);
        if (pages != null) {
            guide.setPages(pages);
        }
    }

    private static void rebuildQuietly(GuideInternals access, MutableGuide guide) {
        try {
            loadPages(access, guide);
        } catch (RuntimeException | LinkageError e) {
            Gmaddons.LOGGER.warn("Live preview could not rebuild the pages of guide {}", guide.getId(), e);
        }
    }

    private static boolean showLatest(GuideInternals access, MutableGuide guide) {
        if (access.pages(guide) == null) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.screen instanceof GuideScreen screen)) {
            return true;
        }
        try {
            if (screen.getGuide() == guide) {
                screen.reloadPage();
            } else if (screen.getGuide() instanceof Guide shown
                    && shown.getId().equals(guide.getId())
                    && screen.getCurrentPageId() != null) {
                minecraft.setScreen(GuideScreen.openNew(guide, PageAnchor.page(screen.getCurrentPageId())));
            }
        } catch (RuntimeException | LinkageError e) {
            Gmaddons.LOGGER.warn("Live preview could not reload the open page of guide {}", guide.getId(), e);
        }
        return true;
    }

    private static void announce(boolean enabled) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getOverlay() != null) {
            return;
        }
        int count = LIVE.size();
        if (announcedOn == null && !enabled) {
            announcedOn = false;
            return;
        }
        if (announcedOn != null && announcedOn == enabled && announcedCount == count) {
            return;
        }
        announcedOn = enabled;
        announcedCount = count;
        Component title =
                Component.translatable(enabled ? "gmaddons.live_preview.toast.on" : "gmaddons.live_preview.toast.off");
        Component detail;
        if (!enabled) {
            detail = Component.translatable("gmaddons.live_preview.toast.off.detail");
        } else if (count == 0) {
            detail = Component.translatable("gmaddons.live_preview.toast.none");
        } else if (count == 1) {
            detail = Component.translatable("gmaddons.live_preview.toast.one");
        } else {
            detail = Component.translatable("gmaddons.live_preview.toast.many", count);
        }
        SystemToast.addOrUpdate(minecraft.getToasts(), TOAST, title, detail);
    }

    private static void assetsChanged(ResourceLocation guideId) {
        if (!(Minecraft.getInstance().screen instanceof GuideScreen screen)
                || !(screen.getGuide() instanceof Guide shown)
                || !shown.getId().equals(guideId)) {
            return;
        }
        try {
            screen.reloadPage();
            if (screen instanceof NavigationHost host) {
                host.gmaddons$refreshNavigation();
            }
        } catch (RuntimeException | LinkageError e) {
            Gmaddons.LOGGER.warn("Live preview could not reload the open page of guide {}", guideId, e);
        }
    }

    private static Optional<Path> find(MutableGuide guide) {
        Path gameDir = FMLPaths.GAMEDIR.get();
        try {
            for (GmaddonsConfig.LiveSource source : GmaddonsConfig.livePreviewSources()) {
                if (source.guide().equals(guide.getId())) {
                    Path folder = gameDir.resolve(source.folder()).normalize();
                    if (Files.isDirectory(folder)) {
                        return Optional.of(folder);
                    }
                    Gmaddons.LOGGER.warn("Live preview folder {} for guide {} does not exist", folder, guide.getId());
                    return Optional.empty();
                }
            }
            String inPack = "assets/" + guide.getDefaultNamespace() + "/" + guide.getContentRootFolder();
            Path kubejs = gameDir.resolve("kubejs").resolve(inPack);
            if (Files.isDirectory(kubejs)) {
                return Optional.of(kubejs);
            }
            List<Pack> selected = new ArrayList<>(
                    Minecraft.getInstance().getResourcePackRepository().getSelectedPacks());
            Collections.reverse(selected);
            for (Pack pack : selected) {
                if (pack.getId().startsWith(FOLDER_PACK_PREFIX)) {
                    Path folder = Minecraft.getInstance()
                            .getResourcePackDirectory()
                            .resolve(pack.getId().substring(FOLDER_PACK_PREFIX.length()))
                            .resolve(inPack);
                    if (Files.isDirectory(folder)) {
                        return Optional.of(folder);
                    }
                }
            }
            return Optional.empty();
        } catch (InvalidPathException e) {
            Gmaddons.LOGGER.warn("Live preview could not look for guide {} on disk", guide.getId(), e);
            return Optional.empty();
        }
    }
}
