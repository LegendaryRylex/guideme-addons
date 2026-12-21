package dev.rylex.gmaddons.client.theme;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ThemeFile {
    private ThemeFile() {}

    public static Theme parse(String json) {
        JsonElement root;
        try {
            root = JsonParser.parseString(json);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("not valid JSON: " + e.getMessage(), e);
        }
        if (!root.isJsonObject()) {
            throw new IllegalArgumentException("must be a JSON object");
        }
        JsonObject object = root.getAsJsonObject();
        if (!object.has("styles") && !object.has("navigation")) {
            throw new IllegalArgumentException("needs a \"styles\" list or a \"navigation\" object");
        }
        Map<String, String> navigation = values(object, "navigation", "the theme file");
        List<ThemeStyle> result = new ArrayList<>();
        if (object.has("styles")) {
            JsonElement styles = object.get("styles");
            if (!styles.isJsonArray()) {
                throw new IllegalArgumentException("\"styles\" must be a list");
            }
            for (JsonElement entry : styles.getAsJsonArray()) {
                result.add(style(entry));
            }
        }
        return new Theme(List.copyOf(result), Map.copyOf(navigation));
    }

    private static ThemeStyle style(JsonElement entry) {
        if (!entry.isJsonObject()) {
            throw new IllegalArgumentException("each style must be an object");
        }
        JsonObject style = entry.getAsJsonObject();
        if (!style.has("name") || !style.get("name").isJsonPrimitive()) {
            throw new IllegalArgumentException("each style needs a \"name\"");
        }
        String name = style.get("name").getAsString();
        String where = "style " + name;
        Map<String, String> page = values(style, "page", where);
        Map<String, String> navigation = values(style, "navigation", where);
        Map<String, String> recipe = values(style, "recipe", where);
        Map<String, Map<String, String>> tags = new LinkedHashMap<>();
        if (style.has("tags")) {
            JsonElement tagsElement = style.get("tags");
            if (!tagsElement.isJsonObject()) {
                throw new IllegalArgumentException("\"tags\" in " + where + " must be an object");
            }
            for (Map.Entry<String, JsonElement> tag :
                    tagsElement.getAsJsonObject().entrySet()) {
                tags.put(tag.getKey(), values(tagsElement.getAsJsonObject(), tag.getKey(), where));
            }
        }
        return new ThemeStyle(name, Map.copyOf(page), Map.copyOf(tags), Map.copyOf(navigation), Map.copyOf(recipe));
    }

    private static Map<String, String> values(JsonObject parent, String key, String where) {
        Map<String, String> result = new LinkedHashMap<>();
        if (!parent.has(key)) {
            return result;
        }
        JsonElement element = parent.get(key);
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("\"" + key + "\" in " + where + " must be an object");
        }
        for (Map.Entry<String, JsonElement> value : element.getAsJsonObject().entrySet()) {
            if (!value.getValue().isJsonPrimitive()) {
                throw new IllegalArgumentException(
                        "\"" + key + "." + value.getKey() + "\" in " + where + " must be a text, number or true/false");
            }
            result.put(value.getKey(), value.getValue().getAsString());
        }
        return result;
    }
}
