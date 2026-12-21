package dev.rylex.gmaddons.client.nav;

import dev.rylex.gmaddons.Gmaddons;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record NavSettings(
        NavSettings.Layout layout, int width, NavSettings.Submenus submenus, NavSettings.Align align) {
    public static final Set<String> KEYS = Set.of("layout", "width", "submenus", "align");
    public static final int DEFAULT_WIDTH = 150;
    public static final int MIN_WIDTH = 60;
    public static final int MAX_WIDTH = 400;

    public enum Layout {
        SIDEBAR,
        HEADER
    }

    public enum Submenus {
        INDENT,
        FLYOUT
    }

    public enum Align {
        LEFT,
        CENTER,
        RIGHT
    }

    public static NavSettings parse(Map<String, String> values) {
        Layout layout = choice(values, "layout", Layout.class, Layout.SIDEBAR);
        Submenus submenus = choice(values, "submenus", Submenus.class, Submenus.INDENT);
        Align align = choice(values, "align", Align.class, Align.LEFT);
        int width = DEFAULT_WIDTH;
        String widthText = values.get("width");
        if (widthText != null) {
            try {
                width = Math.round(Float.parseFloat(widthText.trim()));
                if (width < MIN_WIDTH || width > MAX_WIDTH) {
                    Gmaddons.LOGGER.warn(
                            "Theme navigation width {} is outside {} to {}, clamping it", width, MIN_WIDTH, MAX_WIDTH);
                    width = Math.clamp(width, MIN_WIDTH, MAX_WIDTH);
                }
            } catch (NumberFormatException e) {
                Gmaddons.LOGGER.warn("Theme navigation width must be a number of pixels, got \"{}\"", widthText);
            }
        }
        return new NavSettings(layout, width, submenus, align);
    }

    private static <E extends Enum<E>> E choice(Map<String, String> values, String key, Class<E> type, E fallback) {
        String value = values.get(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            Gmaddons.LOGGER.warn(
                    "Theme navigation {} must be one of {}, got \"{}\"",
                    key,
                    java.util.Arrays.toString(type.getEnumConstants()).toLowerCase(Locale.ROOT),
                    value);
            return fallback;
        }
    }
}
