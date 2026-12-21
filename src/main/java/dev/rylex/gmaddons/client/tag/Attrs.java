package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.client.theme.ThemeState;
import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.color.SymbolicColorResolver;
import guideme.compiler.PageCompiler;
import guideme.document.LytErrorSink;
import guideme.libs.mdast.mdx.model.MdxJsxAttribute;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.BorderStyle;
import guideme.style.TextAlignment;
import java.util.Locale;

final class Attrs {
    private Attrs() {}

    static String string(MdxJsxElementFields el, String name) {
        return el.getAttributeString(name, null);
    }

    static String string(PageCompiler compiler, MdxJsxElementFields el, String name) {
        MdxJsxAttribute attribute = el.getAttribute(name);
        if (attribute != null) {
            if (attribute.hasStringValue()) {
                return attribute.getStringValue();
            }
            if (attribute.hasExpressionValue()) {
                return attribute.getExpressionValue();
            }
            return "";
        }
        return ThemeState.tagDefault(compiler, el.name(), name);
    }

    static Boolean flag(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        if (value == null) {
            return null;
        }
        return switch (value.trim()) {
            case "", "true" -> Boolean.TRUE;
            case "false" -> Boolean.FALSE;
            default -> {
                sink.appendError(compiler, name + " must be true or false", el);
                yield null;
            }
        };
    }

    static int integer(
            PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name, int fallback, int min) {
        String value = string(compiler, el, name);
        if (value == null) {
            return fallback;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed >= min) {
                return parsed;
            }
        } catch (NumberFormatException ignored) {
        }
        sink.appendError(compiler, name + " must be a whole number of at least " + min + ", got \"" + value + "\"", el);
        return fallback;
    }

    static float decimal(
            PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name, float fallback) {
        String value = string(compiler, el, name);
        if (value == null) {
            return fallback;
        }
        try {
            return Float.parseFloat(value.trim());
        } catch (NumberFormatException e) {
            sink.appendError(compiler, name + " must be a number, got \"" + value + "\"", el);
            return fallback;
        }
    }

    static ValueParser.Length length(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        if (value == null) {
            return null;
        }
        try {
            return ValueParser.length(value);
        } catch (IllegalArgumentException e) {
            sink.appendError(
                    compiler,
                    name + " must be pixels like \"120\" or a percentage like \"50%\", got \"" + value + "\"",
                    el);
            return null;
        }
    }

    static <E extends Enum<E>> E choice(
            PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name, Class<E> type, E fallback) {
        String value = string(compiler, el, name);
        if (value == null) {
            return fallback;
        }
        String wanted = value.trim().replace("-", "_").toUpperCase(Locale.ROOT);
        for (E constant : type.getEnumConstants()) {
            if (constant.name().equals(wanted)) {
                return constant;
            }
        }
        StringBuilder allowed = new StringBuilder();
        for (E constant : type.getEnumConstants()) {
            if (!allowed.isEmpty()) {
                allowed.append(", ");
            }
            allowed.append(constant.name().toLowerCase(Locale.ROOT).replace("_", "-"));
        }
        sink.appendError(compiler, name + " must be one of " + allowed + ", got \"" + value + "\"", el);
        return fallback;
    }

    static int[] edges(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        if (value == null) {
            return null;
        }
        try {
            return ValueParser.edges(value);
        } catch (IllegalArgumentException e) {
            sink.appendError(compiler, name + " needs 1 to 4 whole numbers, got \"" + value + "\"", el);
            return null;
        }
    }

    static ColorValue color(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        return value == null ? null : parseColor(compiler, sink, el, name, value.trim());
    }

    static int[] marginEdges(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        if (value == null) {
            return null;
        }
        try {
            return ValueParser.marginEdges(value);
        } catch (IllegalArgumentException e) {
            sink.appendError(compiler, name + " needs 1 to 4 numbers or auto, like \"4\" or \"0 auto\"", el);
            return null;
        }
    }

    static ColorValue[] gradient(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        if (value == null) {
            return null;
        }
        String[] parts = value.trim().split("\\s+");
        if (parts.length != 2) {
            sink.appendError(compiler, name + " needs a top and a bottom colour, like \"#303030 #101010\"", el);
            return null;
        }
        ColorValue top = parseColor(compiler, sink, el, name, parts[0]);
        ColorValue bottom = parseColor(compiler, sink, el, name, parts[1]);
        return top == null || bottom == null ? null : new ColorValue[] {top, bottom};
    }

    static BorderStyle border(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        if (value == null) {
            return null;
        }
        String[] parts = value.trim().split("\\s+");
        int width;
        try {
            width = parts.length == 2 ? Integer.parseInt(parts[0]) : -1;
        } catch (NumberFormatException e) {
            width = -1;
        }
        if (width < 0) {
            sink.appendError(compiler, name + " needs a width and a colour, like \"1 #555555\"", el);
            return null;
        }
        ColorValue color = parseColor(compiler, sink, el, name, parts[1]);
        return color == null ? null : new BorderStyle(color, width);
    }

    static TextAlignment alignment(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = string(compiler, el, name);
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "left" -> TextAlignment.LEFT;
            case "center" -> TextAlignment.CENTER;
            case "right" -> TextAlignment.RIGHT;
            default -> {
                sink.appendError(compiler, name + " must be left, center or right", el);
                yield null;
            }
        };
    }

    static ColorValue parseColor(
            PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name, String value) {
        if (value.startsWith("#")) {
            try {
                return new ConstantColor(ValueParser.hexColor(value));
            } catch (IllegalArgumentException e) {
                sink.appendError(compiler, name + " colour must be #RRGGBB or #AARRGGBB, got \"" + value + "\"", el);
                return null;
            }
        }
        ColorValue color = SymbolicColorResolver.resolve(compiler, value);
        if (color == null) {
            sink.appendError(compiler, name + " has an unknown colour id \"" + value + "\"", el);
        }
        return color;
    }
}
