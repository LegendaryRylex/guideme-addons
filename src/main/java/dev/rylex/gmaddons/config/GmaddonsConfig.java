package dev.rylex.gmaddons.config;

import dev.rylex.gmaddons.Gmaddons;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class GmaddonsConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    private static final String JEI_SEARCH_PREFIX_DEFAULT = "?";
    private static final ModConfigSpec.ConfigValue<String> JEI_SEARCH_PREFIX;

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
        CLIENT_SPEC = builder.build();
    }

    private GmaddonsConfig() {}

    public static String jeiSearchPrefix() {
        return CLIENT_SPEC.isLoaded() ? JEI_SEARCH_PREFIX.get().trim() : JEI_SEARCH_PREFIX_DEFAULT;
    }
}
