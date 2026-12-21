package dev.rylex.gmaddons.client.theme;

import java.util.Map;

public record ThemeStyle(
        String name, Map<String, String> page, Map<String, Map<String, String>> tags, Map<String, String> navigation) {
    public static final ThemeStyle NONE = new ThemeStyle("", Map.of(), Map.of(), Map.of());

    public String tagDefault(String tag, String attribute) {
        Map<String, String> defaults = tags.get(tag);
        return defaults == null ? null : defaults.get(attribute);
    }
}
