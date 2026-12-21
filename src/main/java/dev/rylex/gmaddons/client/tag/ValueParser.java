package dev.rylex.gmaddons.client.tag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ValueParser {
    public static final int AUTO = -1;

    private ValueParser() {}

    public static int[] edges(String value) {
        int[] edges = marginEdges(value);
        for (int edge : edges) {
            if (edge == AUTO) {
                throw new IllegalArgumentException("auto only works in a margin");
            }
        }
        return edges;
    }

    public static int[] marginEdges(String value) {
        String[] parts = value.trim().split("\\s+");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equalsIgnoreCase("auto")) {
                numbers[i] = AUTO;
                continue;
            }
            numbers[i] = Integer.parseInt(parts[i]);
            if (numbers[i] < 0) {
                throw new IllegalArgumentException("negative value " + numbers[i]);
            }
        }
        return switch (numbers.length) {
            case 1 -> new int[] {numbers[0], numbers[0], numbers[0], numbers[0]};
            case 2 -> new int[] {numbers[0], numbers[1], numbers[0], numbers[1]};
            case 3 -> new int[] {numbers[0], numbers[1], numbers[2], numbers[1]};
            case 4 -> numbers;
            default -> throw new IllegalArgumentException("expected 1 to 4 numbers");
        };
    }

    public static int hexColor(String value) {
        String hex = value.startsWith("#") ? value.substring(1) : value;
        if (!hex.matches("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) {
            throw new IllegalArgumentException("expected #RRGGBB or #AARRGGBB");
        }
        int parsed = Integer.parseUnsignedInt(hex, 16);
        return hex.length() == 6 ? 0xFF000000 | parsed : parsed;
    }

    public static Length length(String value) {
        String text = value.trim();
        boolean percent = text.endsWith("%");
        if (percent) {
            text = text.substring(0, text.length() - 1).trim();
        }
        if (!text.matches("\\d+(\\.\\d+)?")) {
            throw new IllegalArgumentException("expected a number of pixels or a percentage");
        }
        float number = Float.parseFloat(text);
        if (percent && number > 100) {
            throw new IllegalArgumentException("a percentage cannot be over 100");
        }
        return new Length(number, percent);
    }

    public record Length(float value, boolean percent) {
        public int resolve(int available) {
            return percent ? Math.round(available * value / 100f) : Math.round(value);
        }
    }

    public static Gradient gradient(String value) {
        List<String> parts = new ArrayList<>(List.of(value.trim().split("\\s+")));
        boolean horizontal = false;
        boolean reversed = false;
        if (!parts.isEmpty() && parts.getFirst().equalsIgnoreCase("to")) {
            if (parts.size() < 2) {
                throw new IllegalArgumentException("\"to\" needs a direction: top, bottom, left or right");
            }
            String direction = parts.get(1).toLowerCase(Locale.ROOT);
            switch (direction) {
                case "bottom" -> {}
                case "top" -> reversed = true;
                case "right" -> horizontal = true;
                case "left" -> {
                    horizontal = true;
                    reversed = true;
                }
                default -> throw new IllegalArgumentException("unknown direction \"" + parts.get(1) + "\"");
            }
            parts = parts.subList(2, parts.size());
        }
        if (parts.size() < 2) {
            throw new IllegalArgumentException("needs at least two colours");
        }
        List<String> colours = new ArrayList<>(parts);
        if (reversed) {
            Collections.reverse(colours);
        }
        return new Gradient(horizontal, List.copyOf(colours));
    }

    public record Gradient(boolean horizontal, List<String> colours) {}

    public enum SizeMode {
        STRETCH,
        COVER,
        CONTAIN,
        AUTO,
        FIXED
    }

    public record BackgroundSize(SizeMode mode, Length width, Length height) {
        public static final BackgroundSize STRETCH = new BackgroundSize(SizeMode.STRETCH, null, null);
        public static final BackgroundSize NATURAL = new BackgroundSize(SizeMode.AUTO, null, null);
    }

    public static BackgroundSize backgroundSize(String value) {
        String text = value.trim().toLowerCase(Locale.ROOT);
        switch (text) {
            case "stretch":
                return BackgroundSize.STRETCH;
            case "cover":
                return new BackgroundSize(SizeMode.COVER, null, null);
            case "contain":
                return new BackgroundSize(SizeMode.CONTAIN, null, null);
            case "auto":
            case "auto auto":
                return BackgroundSize.NATURAL;
            default:
                break;
        }
        String[] parts = text.split("\\s+");
        if (parts.length > 2) {
            throw new IllegalArgumentException("expected stretch, cover, contain, auto, or a width and height");
        }
        Length width = parts[0].equals("auto") ? null : length(parts[0]);
        Length height = parts.length < 2 || parts[1].equals("auto") ? null : length(parts[1]);
        return new BackgroundSize(SizeMode.FIXED, width, height);
    }

    public static float[] position(String value) {
        String[] parts = value.trim().toLowerCase(Locale.ROOT).split("\\s+");
        if (parts.length == 0 || parts.length > 2 || parts[0].isEmpty()) {
            throw new IllegalArgumentException(
                    "expected one or two of left, center, right, top, bottom or a percentage");
        }
        Float x = null;
        Float y = null;
        List<Float> loose = new ArrayList<>();
        for (String part : parts) {
            switch (part) {
                case "left" -> x = set(x, 0f, part);
                case "right" -> x = set(x, 1f, part);
                case "top" -> y = set(y, 0f, part);
                case "bottom" -> y = set(y, 1f, part);
                case "center" -> loose.add(0.5f);
                default -> {
                    Length length = length(part);
                    if (!length.percent()) {
                        throw new IllegalArgumentException(
                                "a position takes keywords or percentages, not \"" + part + "\"");
                    }
                    loose.add(length.value() / 100f);
                }
            }
        }
        for (Float number : loose) {
            if (x == null) {
                x = number;
            } else if (y == null) {
                y = number;
            }
        }
        return new float[] {x == null ? 0.5f : x, y == null ? 0.5f : y};
    }

    private static Float set(Float current, float value, String word) {
        if (current != null) {
            throw new IllegalArgumentException("\"" + word + "\" clashes with the other position word");
        }
        return value;
    }

    public static String slug(String text) {
        return text.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", "-");
    }
}
