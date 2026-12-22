package dev.rylex.gmaddons.client.theme;

import dev.rylex.gmaddons.Gmaddons;
import guideme.Guide;
import guideme.Guides;
import guideme.PageCollection;
import guideme.compiler.PageCompiler;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public final class ThemeState {
    private static final String FILE = "theme.json";
    private static final Map<PageCompiler, Active> ACTIVE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<PageCollection, GuideTheme> GUIDES = Collections.synchronizedMap(new WeakHashMap<>());

    private ThemeState() {}

    public static void begin(PageCompiler compiler, String requested) {
        Theme theme = load(compiler);
        ThemeStyle chosen = theme.style(requested);
        ACTIVE.put(compiler, new Active(theme, chosen));
        PageCollection guide = compiler.getPageCollection();
        if (guide != null) {
            GuideTheme published = GUIDES.computeIfAbsent(guide, key -> new GuideTheme());
            published.theme = theme;
            published.pageStyles.put(compiler.getPageId(), chosen.name());
        }
    }

    public static ThemeStyle style(PageCompiler compiler) {
        Active active = ACTIVE.get(compiler);
        if (active == null) {
            begin(compiler, null);
            active = ACTIVE.get(compiler);
        }
        return active.chosen();
    }

    public static boolean hasStyle(PageCompiler compiler, String name) {
        style(compiler);
        return ACTIVE.get(compiler).theme().styles().stream()
                .anyMatch(style -> style.name().equals(name));
    }

    public static String tagDefault(PageCompiler compiler, String tag, String attribute) {
        return style(compiler).tagDefault(tag, attribute);
    }

    /** The theme last read while compiling one of the guide's pages, or {@link Theme#EMPTY} before any page has compiled. */
    public static Theme theme(PageCollection guide) {
        GuideTheme published = GUIDES.get(guide);
        return published == null || published.theme == null ? Theme.EMPTY : published.theme;
    }

    public static ThemeStyle pageStyle(PageCollection guide, ResourceLocation pageId) {
        GuideTheme published = GUIDES.get(guide);
        if (published == null || published.theme == null) {
            return ThemeStyle.NONE;
        }
        return published.theme.style(pageId == null ? null : published.pageStyles.get(pageId));
    }

    private static String namespace(PageCompiler compiler) {
        PageCollection pages = compiler.getPageCollection();
        if (pages instanceof Guide guide) {
            return guide.getDefaultNamespace();
        }
        return Guides.getAll().stream()
                .filter(guide -> pages != null && pages.equals(guide))
                .map(Guide::getDefaultNamespace)
                .findFirst()
                .orElse(compiler.getPageId().getNamespace());
    }

    private static Theme load(PageCompiler compiler) {
        String namespace = namespace(compiler);
        ResourceLocation guideFile = ResourceLocation.fromNamespaceAndPath(namespace, FILE);
        byte[] bytes = compiler.loadAsset(guideFile);
        String source = guideFile + " in the guide";
        if (bytes == null) {
            ResourceLocation packFile = Gmaddons.id(FILE);
            bytes = read(packFile);
            source = packFile.toString();
        }
        if (bytes == null) {
            return Theme.EMPTY;
        }
        try {
            return ThemeFile.parse(new String(bytes, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            Gmaddons.LOGGER.warn("Ignoring theme file {}: {}", source, e.getMessage());
            return Theme.EMPTY;
        }
    }

    private static byte[] read(ResourceLocation id) {
        Optional<Resource> resource =
                Minecraft.getInstance().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            return null;
        }
        try (InputStream in = resource.get().open()) {
            return in.readAllBytes();
        } catch (IOException e) {
            Gmaddons.LOGGER.warn("Could not read theme file {}", id, e);
            return null;
        }
    }

    private record Active(Theme theme, ThemeStyle chosen) {}

    private static final class GuideTheme {
        private volatile Theme theme;
        private final Map<ResourceLocation, String> pageStyles = new ConcurrentHashMap<>();
    }
}
