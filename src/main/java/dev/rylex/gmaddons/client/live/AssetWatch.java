package dev.rylex.gmaddons.client.live;

import dev.rylex.gmaddons.Gmaddons;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;

final class AssetWatch {
    private static final long INTERVAL_MILLIS = 750;
    private static final int MAX_DEPTH = 16;
    private static final Map<ResourceLocation, Path> FOLDERS = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, Map<Path, Stamp>> SEEN = new HashMap<>();
    private static final Set<ResourceLocation> CHANGED = ConcurrentHashMap.newKeySet();
    private static ScheduledExecutorService scanner;

    private AssetWatch() {}

    private record Stamp(long modified, long size) {}

    static synchronized void watch(ResourceLocation guide, Path folder) {
        FOLDERS.put(guide, folder);
        if (scanner == null) {
            scanner = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "gmaddons live preview assets");
                thread.setDaemon(true);
                return thread;
            });
            scanner.scheduleWithFixedDelay(
                    AssetWatch::scanAll, INTERVAL_MILLIS, INTERVAL_MILLIS, TimeUnit.MILLISECONDS);
        }
    }

    static void unwatch(ResourceLocation guide) {
        FOLDERS.remove(guide);
        CHANGED.remove(guide);
    }

    static void takeChanges(Consumer<ResourceLocation> changed) {
        if (CHANGED.isEmpty()) {
            return;
        }
        for (ResourceLocation guide : Set.copyOf(CHANGED)) {
            CHANGED.remove(guide);
            if (FOLDERS.containsKey(guide)) {
                changed.accept(guide);
            }
        }
    }

    private static void scanAll() {
        try {
            SEEN.keySet().retainAll(FOLDERS.keySet());
            for (Map.Entry<ResourceLocation, Path> entry : FOLDERS.entrySet()) {
                Map<Path, Stamp> now = scan(entry.getValue());
                Map<Path, Stamp> before = SEEN.put(entry.getKey(), now);
                if (before != null && !before.equals(now)) {
                    CHANGED.add(entry.getKey());
                }
            }
        } catch (RuntimeException e) {
            Gmaddons.LOGGER.warn("Live preview could not check guide images and theme files for changes", e);
        }
    }

    private static Map<Path, Stamp> scan(Path folder) {
        Map<Path, Stamp> stamps = new HashMap<>();
        if (!Files.isDirectory(folder)) {
            return stamps;
        }
        try (Stream<Path> files = Files.walk(folder, MAX_DEPTH)) {
            files.forEach(file -> {
                if (file.getFileName().toString().endsWith(".md")) {
                    return;
                }
                try {
                    BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class);
                    if (attributes.isRegularFile()) {
                        stamps.put(file, new Stamp(attributes.lastModifiedTime().toMillis(), attributes.size()));
                    }
                } catch (IOException ignored) {
                }
            });
        } catch (IOException | UncheckedIOException ignored) {
        }
        return stamps;
    }
}
