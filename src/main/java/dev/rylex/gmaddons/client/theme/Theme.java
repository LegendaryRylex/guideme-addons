package dev.rylex.gmaddons.client.theme;

import java.util.List;
import java.util.Map;

public record Theme(List<ThemeStyle> styles, Map<String, String> navigation) {
    public static final Theme EMPTY = new Theme(List.of(), Map.of());

    public boolean styledNavigation() {
        return !navigation.isEmpty()
                || styles.stream().anyMatch(style -> !style.navigation().isEmpty());
    }

    public ThemeStyle style(String name) {
        if (name != null) {
            for (ThemeStyle style : styles) {
                if (style.name().equals(name)) {
                    return style;
                }
            }
        }
        return styles.isEmpty() ? ThemeStyle.NONE : styles.getFirst();
    }
}
