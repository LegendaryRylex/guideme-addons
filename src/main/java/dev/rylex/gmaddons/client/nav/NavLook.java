package dev.rylex.gmaddons.client.nav;

import dev.rylex.gmaddons.Gmaddons;
import dev.rylex.gmaddons.client.look.Background;
import dev.rylex.gmaddons.client.look.Looks;
import guideme.PageCollection;
import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.color.SymbolicColor;
import guideme.render.GuidePageTexture;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

final class NavLook {
    static final ColorValue DEFAULT_HEADER = new ConstantColor(0xA0000000);
    static final ColorValue DEFAULT_MENU = new ConstantColor(0xF0141418);

    final Background background;
    final ColorValue text;
    final ColorValue hoverText;
    final ColorValue hoverBackground;
    final ColorValue currentText;
    final ColorValue currentBackground;
    final ColorValue menuBackground;
    final ColorValue menuBorder;
    final ColorValue separator;
    final Style style;
    final float scale;

    private NavLook(Map<String, String> values, PageCollection guide, String namespace, String where) {
        background = Looks.background(
                values,
                Looks::colorOrNull,
                src -> image(guide, namespace, src),
                (key, value) -> invalid(where, key, value));
        text = color(values, "color", SymbolicColor.BODY_TEXT, where);
        hoverText = color(values, "hoverColor", SymbolicColor.LINK, where);
        hoverBackground = color(values, "hoverBackground", SymbolicColor.NAVBAR_ROW_HOVER, where);
        currentText = color(values, "currentColor", text, where);
        currentBackground = color(values, "currentBackground", SymbolicColor.NAVBAR_ROW_CURRENT, where);
        menuBackground = color(values, "menuBackground", DEFAULT_MENU, where);
        menuBorder = color(values, "menuBorder", SymbolicColor.HEADER1_SEPARATOR, where);
        separator = color(values, "separator", SymbolicColor.HEADER1_SEPARATOR, where);
        Style built = Style.EMPTY;
        String font = values.get("font");
        if (font != null) {
            Identifier id = Identifier.tryParse(font.trim());
            if (id == null) {
                invalid(where, "font", font);
            } else {
                built = built.withFont(new FontDescription.Resource(id));
            }
        }
        String bold = values.get("bold");
        if (bold != null) {
            built = built.withBold(Boolean.parseBoolean(bold.trim()));
        }
        style = built;
        float parsedScale = 1f;
        String size = values.get("fontSize");
        if (size != null) {
            try {
                parsedScale = Math.clamp(Float.parseFloat(size.trim()), 0.5f, 3f);
            } catch (NumberFormatException e) {
                invalid(where, "fontSize", size);
            }
        }
        scale = parsedScale;
    }

    static NavLook of(
            Map<String, String> base,
            Map<String, String> override,
            String styleName,
            PageCollection guide,
            String namespace) {
        Map<String, String> merged = new LinkedHashMap<>(base);
        for (Map.Entry<String, String> entry : override.entrySet()) {
            if (NavSettings.KEYS.contains(entry.getKey())) {
                Gmaddons.LOGGER.warn(
                        "Theme style {} sets navigation {}, which only the theme file's own navigation block can set",
                        styleName,
                        entry.getKey());
                continue;
            }
            merged.put(entry.getKey(), entry.getValue());
        }
        String where = override.isEmpty() ? "the theme file's navigation" : "style " + styleName + "'s navigation";
        return new NavLook(merged, guide, namespace, where);
    }

    private static ColorValue color(Map<String, String> values, String key, ColorValue fallback, String where) {
        String value = values.get(key);
        if (value == null) {
            return fallback;
        }
        ColorValue parsed = Looks.colorOrNull(value);
        if (parsed == null) {
            invalid(where, key, value);
            return fallback;
        }
        return parsed;
    }

    private static GuidePageTexture image(PageCollection guide, String namespace, String src) {
        String text = src.trim();
        Identifier id = text.contains(":") ? Identifier.tryParse(text) : Identifier.tryBuild(namespace, text);
        if (id == null) {
            return null;
        }
        byte[] content = guide.loadAsset(id);
        return content == null ? null : GuidePageTexture.load(id, content);
    }

    private static void invalid(String where, String key, String value) {
        Gmaddons.LOGGER.warn("Ignoring {} {} in {}", key, "\"" + value + "\"", where);
    }
}
