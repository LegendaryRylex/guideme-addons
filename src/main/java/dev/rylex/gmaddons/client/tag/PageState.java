package dev.rylex.gmaddons.client.tag;

import guideme.compiler.PageCompiler;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/** Values set by clicks last while the same page is reloaded by those clicks, and reset on any other compile. */
final class PageState {
    private static final Map<Integer, Integer> VALUES = new HashMap<>();
    private static final Map<Integer, Object> KEPT = new HashMap<>();
    private static ResourceLocation page;
    private static boolean changed;
    private static WeakReference<PageCompiler> compiling = new WeakReference<>(null);

    private PageState() {}

    static int key(MdxJsxElementFields el, String fallback) {
        return el.position() != null ? el.position().start().offset() : fallback.hashCode();
    }

    static int get(PageCompiler compiler, int key, int fallback) {
        begin(compiler);
        return VALUES.getOrDefault(key, fallback);
    }

    static <T> T keep(PageCompiler compiler, int key, Class<T> type, Supplier<T> fresh) {
        begin(compiler);
        Object value = KEPT.get(key);
        if (!type.isInstance(value)) {
            value = fresh.get();
            KEPT.put(key, value);
        }
        return type.cast(value);
    }

    private static void begin(PageCompiler compiler) {
        if (compiling.get() != compiler) {
            compiling = new WeakReference<>(compiler);
            if (!changed || !compiler.getPageId().equals(page)) {
                VALUES.clear();
                KEPT.clear();
                page = compiler.getPageId();
            }
            changed = false;
        }
    }

    static void set(ResourceLocation pageId, int key, int value) {
        if (!pageId.equals(page)) {
            VALUES.clear();
            KEPT.clear();
            page = pageId;
        }
        VALUES.put(key, value);
        changed = true;
    }
}
