package dev.rylex.gmaddons.client.look;

import dev.rylex.gmaddons.client.tag.ValueParser;
import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.color.SymbolicColor;
import guideme.render.GuidePageTexture;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

public final class Looks {
    private Looks() {}

    public static ColorValue color(String value) {
        String text = value.trim();
        if (text.startsWith("#")) {
            return new ConstantColor(ValueParser.hexColor(text));
        }
        try {
            return SymbolicColor.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("expected #RRGGBB, #AARRGGBB or a GuideMe colour name");
        }
    }

    public static Background background(
            Map<String, String> values,
            Function<String, ColorValue> colors,
            Function<String, GuidePageTexture> images,
            BiConsumer<String, String> invalid) {
        Background fill = new Background();
        String color = values.get("background");
        if (color != null) {
            ColorValue parsed = colors.apply(color);
            if (parsed == null) {
                invalid.accept("background", color);
            } else {
                fill.setColor(parsed);
            }
        }
        String gradient = values.get("gradient");
        if (gradient != null) {
            try {
                ValueParser.Gradient parsed = ValueParser.gradient(gradient);
                ColorValue[] stops = new ColorValue[parsed.colours().size()];
                for (int i = 0; i < stops.length; i++) {
                    stops[i] = colors.apply(parsed.colours().get(i));
                    if (stops[i] == null) {
                        throw new IllegalArgumentException("bad colour");
                    }
                }
                fill.setGradient(stops, parsed.horizontal());
            } catch (IllegalArgumentException e) {
                invalid.accept("gradient", gradient);
            }
        }
        String image = values.get("backgroundImage");
        if (image != null) {
            GuidePageTexture texture = images.apply(image);
            if (texture == null) {
                invalid.accept("backgroundImage", image);
            } else {
                fill.setImage(texture);
            }
        }
        String sprite = values.get("backgroundSprite");
        if (sprite != null) {
            ResourceLocation id = ResourceLocation.tryParse(sprite.trim());
            if (id == null) {
                invalid.accept("backgroundSprite", sprite);
            } else {
                fill.setSprite(id);
            }
        }
        String repeat = values.get("backgroundRepeat");
        if (repeat != null) {
            try {
                fill.setRepeat(Background.Repeat.parse(repeat));
            } catch (IllegalArgumentException e) {
                invalid.accept("backgroundRepeat", repeat);
            }
        }
        String size = values.get("backgroundSize");
        if (size != null) {
            try {
                fill.setSize(ValueParser.backgroundSize(size));
            } catch (IllegalArgumentException e) {
                invalid.accept("backgroundSize", size);
            }
        }
        String position = values.get("backgroundPosition");
        if (position != null) {
            try {
                fill.setPosition(ValueParser.position(position));
            } catch (IllegalArgumentException e) {
                invalid.accept("backgroundPosition", position);
            }
        }
        return fill;
    }

    public static ColorValue colorOrNull(String value) {
        try {
            return color(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
