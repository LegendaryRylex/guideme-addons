package dev.rylex.gmaddons.client.live;

import dev.rylex.gmaddons.Gmaddons;
import guideme.compiler.ParsedGuidePage;
import guideme.internal.MutableGuide;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

final class GuideInternals {
    private final Field sourceFolder;
    private final Field sourceNamespace;
    private final Field watcher;
    private final Field developmentPages;
    private final Field pages;
    private final Method closeWatcher;

    GuideInternals() throws ReflectiveOperationException {
        sourceFolder = field("developmentSourceFolder", Path.class);
        sourceNamespace = field("developmentSourceNamespace", String.class);
        developmentPages = field("developmentPages", Map.class);
        pages = field("pages", Map.class);
        Class<?> watcherClass = Class.forName("guideme.internal.GuideSourceWatcher");
        watcher = field("watcher", watcherClass);
        closeWatcher = watcherClass.getDeclaredMethod("close");
        closeWatcher.setAccessible(true);
        MutableGuide.class.getMethod("watchDevelopmentSources");
        MutableGuide.class.getMethod("setPages", Map.class);
        MutableGuide.class.getMethod("getDevelopmentSourceFolder");
        MutableGuide.class.getMethod("getContentRootFolder");
    }

    private static Field field(String name, Class<?> type) throws ReflectiveOperationException {
        Field field = MutableGuide.class.getDeclaredField(name);
        if (field.getType() != type) {
            throw new NoSuchFieldException(name + " is a " + field.getType().getName());
        }
        field.setAccessible(true);
        return field;
    }

    void setSource(MutableGuide guide, Path folder, String namespace) {
        try {
            sourceFolder.set(guide, folder);
            sourceNamespace.set(guide, namespace);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    void clearSource(MutableGuide guide) {
        try {
            ((Map<?, ?>) developmentPages.get(guide)).clear();
            sourceFolder.set(guide, null);
            sourceNamespace.set(guide, null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    void closeWatcher(MutableGuide guide) {
        try {
            Object current = watcher.get(guide);
            if (current != null) {
                watcher.set(guide, null);
                closeWatcher.invoke(current);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Gmaddons.LOGGER.warn("Live preview could not stop watching guide {}", guide.getId(), e);
        }
    }

    @SuppressWarnings("unchecked")
    Map<ResourceLocation, ParsedGuidePage> pages(MutableGuide guide) {
        try {
            return (Map<ResourceLocation, ParsedGuidePage>) pages.get(guide);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
