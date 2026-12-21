package dev.rylex.gmaddons.config;

import dev.rylex.gmaddons.Gmaddons;
import java.util.List;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class GmaddonsConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    private static final String JEI_SEARCH_PREFIX_DEFAULT = "?";
    private static final ModConfigSpec.ConfigValue<String> JEI_SEARCH_PREFIX;
    private static final ModConfigSpec.BooleanValue LIVE_PREVIEW;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> LIVE_PREVIEW_SOURCES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        JEI_SEARCH_PREFIX = builder.comment(
                        "Start a JEI search with this text to search every guide's pages instead of items.",
                        "Leave it empty to turn guide search in JEI off.",
                        "It cannot start with one of JEI's own search characters: @ # $ % ^ &")
                .translation(Gmaddons.MOD_ID + ".configuration.jei_search_prefix")
                .define(
                        "jei_search_prefix",
                        JEI_SEARCH_PREFIX_DEFAULT,
                        value -> value instanceof String text
                                && (text.isBlank()
                                        || "@#$%^&".indexOf(text.strip().charAt(0)) < 0));
        LIVE_PREVIEW = builder.comment(
                        "Read guide pages straight from folders on disk and reload them as you save,",
                        "the same as GuideMe's guideme.<namespace>.<path>.sources Java argument, for every guide at once.",
                        "A guide whose files sit in kubejs/assets or in an unzipped resource pack that is turned on is found on its own.",
                        "Guides set up with the Java argument are left alone.")
                .translation(Gmaddons.MOD_ID + ".configuration.live_preview")
                .define("live_preview", false);
        LIVE_PREVIEW_SOURCES = builder.comment(
                        "Folders for guides that are not found on their own, such as a mod's guide while you work on its source.",
                        "Each entry is <guide id>=<folder>, for example \"ae2:guide=../AE2/guidebook\".",
                        "A relative folder starts at the game directory. The folder holds index.md and the other pages.")
                .translation(Gmaddons.MOD_ID + ".configuration.live_preview_sources")
                .defineListAllowEmpty(
                        "live_preview_sources",
                        List.of(),
                        () -> "namespace:guide=folder",
                        value -> value instanceof String text && LiveSource.parse(text) != null);
        CLIENT_SPEC = builder.build();
    }

    private GmaddonsConfig() {}

    public record LiveSource(ResourceLocation guide, String folder) {
        public static LiveSource parse(String entry) {
            int split = entry.indexOf('=');
            if (split <= 0 || split == entry.length() - 1) {
                return null;
            }
            ResourceLocation guide =
                    ResourceLocation.tryParse(entry.substring(0, split).strip());
            String folder = entry.substring(split + 1).strip();
            return guide == null || folder.isEmpty() ? null : new LiveSource(guide, folder);
        }
    }

    public static boolean livePreview() {
        return CLIENT_SPEC.isLoaded() && LIVE_PREVIEW.get();
    }

    public static List<LiveSource> livePreviewSources() {
        if (!CLIENT_SPEC.isLoaded()) {
            return List.of();
        }
        return LIVE_PREVIEW_SOURCES.get().stream()
                .map(LiveSource::parse)
                .filter(Objects::nonNull)
                .toList();
    }

    public static String jeiSearchPrefix() {
        return CLIENT_SPEC.isLoaded() ? JEI_SEARCH_PREFIX.get().trim() : JEI_SEARCH_PREFIX_DEFAULT;
    }
}
