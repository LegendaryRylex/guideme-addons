package dev.rylex.gmaddons.client.look;

import dev.rylex.gmaddons.client.tag.ValueParser;
import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.document.LytRect;
import guideme.document.LytSize;
import guideme.render.GuidePageTexture;
import guideme.render.RenderContext;
import java.util.Locale;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class Background {
    private static final int MAX_TILES = 4096;

    public enum Repeat {
        NO_REPEAT,
        REPEAT,
        REPEAT_X,
        REPEAT_Y;

        public static Repeat parse(String value) {
            return switch (value.trim().toLowerCase(Locale.ROOT)) {
                case "no-repeat" -> NO_REPEAT;
                case "repeat" -> REPEAT;
                case "repeat-x" -> REPEAT_X;
                case "repeat-y" -> REPEAT_Y;
                default -> throw new IllegalArgumentException("expected repeat, repeat-x, repeat-y or no-repeat");
            };
        }
    }

    private ColorValue color;
    private ColorValue[] stops;
    private boolean horizontal;
    private Identifier sprite;
    private GuidePageTexture image;
    private ValueParser.BackgroundSize size;
    private Repeat repeat = Repeat.NO_REPEAT;
    private float positionX;
    private float positionY;

    public void setColor(ColorValue color) {
        this.color = color;
    }

    public void setGradient(ColorValue[] stops, boolean horizontal) {
        this.stops = stops;
        this.horizontal = horizontal;
    }

    public void setSprite(Identifier sprite) {
        this.sprite = sprite;
    }

    public void setImage(GuidePageTexture image) {
        this.image = image;
    }

    public void setSize(ValueParser.BackgroundSize size) {
        this.size = size;
    }

    public void setRepeat(Repeat repeat) {
        this.repeat = repeat;
    }

    public void setPosition(float[] position) {
        this.positionX = position[0];
        this.positionY = position[1];
    }

    public boolean isEmpty() {
        return color == null && stops == null && sprite == null && image == null;
    }

    public boolean repeats() {
        return image != null && repeat != Repeat.NO_REPEAT;
    }

    public void paint(RenderContext context, LytRect area, LytRect clip) {
        if (area.width() <= 0 || area.height() <= 0) {
            return;
        }
        if (color != null) {
            context.fillRect(area, color);
        }
        if (sprite != null) {
            context.guiGraphics()
                    .blitSprite(RenderPipelines.GUI_TEXTURED, sprite, area.x(), area.y(), area.width(), area.height());
        }
        if (image != null) {
            paintImage(context, area, clip);
        }
        if (stops != null) {
            paintGradient(context, area);
        }
    }

    private void paintGradient(RenderContext context, LytRect area) {
        int segments = stops.length - 1;
        int span = horizontal ? area.width() : area.height();
        for (int i = 0; i < segments; i++) {
            int start = span * i / segments;
            int end = span * (i + 1) / segments;
            if (end <= start) {
                continue;
            }
            ColorValue from = stops[i];
            ColorValue to = stops[i + 1];
            if (horizontal) {
                context.fillRect(
                        new LytRect(area.x() + start, area.y(), end - start, area.height()), from, to, to, from);
            } else {
                context.fillRect(
                        new LytRect(area.x(), area.y() + start, area.width(), end - start), from, from, to, to);
            }
        }
    }

    private void paintImage(RenderContext context, LytRect area, LytRect clip) {
        LytSize natural = image.getSize();
        int[] tile = tileSize(area, natural.width(), natural.height());
        int tileWidth = tile[0];
        int tileHeight = tile[1];
        if (tileWidth <= 0 || tileHeight <= 0) {
            return;
        }
        int originX = area.x() + Math.round((area.width() - tileWidth) * positionX);
        int originY = area.y() + Math.round((area.height() - tileHeight) * positionY);
        LytRect visible = intersect(area, clip);
        if (visible == null) {
            return;
        }
        boolean acrossX = repeat == Repeat.REPEAT || repeat == Repeat.REPEAT_X;
        boolean acrossY = repeat == Repeat.REPEAT || repeat == Repeat.REPEAT_Y;
        int firstX = acrossX ? originX - ceilDiv(originX - visible.x(), tileWidth) * tileWidth : originX;
        int firstY = acrossY ? originY - ceilDiv(originY - visible.y(), tileHeight) * tileHeight : originY;
        int lastX = acrossX ? visible.right() : originX + 1;
        int lastY = acrossY ? visible.bottom() : originY + 1;
        Identifier texture = image.use();
        int drawn = 0;
        for (int y = firstY; y < lastY && drawn < MAX_TILES; y += tileHeight) {
            for (int x = firstX; x < lastX && drawn < MAX_TILES; x += tileWidth) {
                drawTile(context, texture, new LytRect(x, y, tileWidth, tileHeight), visible);
                drawn++;
            }
        }
    }

    private int[] tileSize(LytRect area, int naturalWidth, int naturalHeight) {
        ValueParser.BackgroundSize chosen = size;
        if (chosen == null) {
            chosen = repeat == Repeat.NO_REPEAT
                    ? ValueParser.BackgroundSize.STRETCH
                    : ValueParser.BackgroundSize.NATURAL;
        }
        if (naturalWidth <= 0 || naturalHeight <= 0) {
            return new int[] {area.width(), area.height()};
        }
        float aspect = naturalWidth / (float) naturalHeight;
        return switch (chosen.mode()) {
            case STRETCH -> new int[] {area.width(), area.height()};
            case AUTO -> new int[] {naturalWidth, naturalHeight};
            case COVER, CONTAIN -> {
                float scaleX = area.width() / (float) naturalWidth;
                float scaleY = area.height() / (float) naturalHeight;
                float scale = chosen.mode() == ValueParser.SizeMode.COVER
                        ? Math.max(scaleX, scaleY)
                        : Math.min(scaleX, scaleY);
                yield new int[] {Math.round(naturalWidth * scale), Math.round(naturalHeight * scale)};
            }
            case FIXED -> {
                Integer width = chosen.width() == null ? null : chosen.width().resolve(area.width());
                Integer height =
                        chosen.height() == null ? null : chosen.height().resolve(area.height());
                if (width == null && height == null) {
                    yield new int[] {naturalWidth, naturalHeight};
                }
                if (width == null) {
                    width = Math.round(height * aspect);
                }
                if (height == null) {
                    height = Math.round(width / aspect);
                }
                yield new int[] {width, height};
            }
        };
    }

    private static void drawTile(RenderContext context, Identifier texture, LytRect tile, LytRect visible) {
        LytRect shown = intersect(tile, visible);
        if (shown == null) {
            return;
        }
        float u0 = (shown.x() - tile.x()) / (float) tile.width();
        float v0 = (shown.y() - tile.y()) / (float) tile.height();
        float u1 = (shown.right() - tile.x()) / (float) tile.width();
        float v1 = (shown.bottom() - tile.y()) / (float) tile.height();
        ColorValue white = ConstantColor.WHITE;
        context.fillTexturedRect(shown, texture, white, white, white, white, u0, v0, u1, v1);
    }

    private static LytRect intersect(LytRect a, LytRect b) {
        if (b == null) {
            return a;
        }
        int left = Math.max(a.x(), b.x());
        int top = Math.max(a.y(), b.y());
        int right = Math.min(a.right(), b.right());
        int bottom = Math.min(a.bottom(), b.bottom());
        if (right <= left || bottom <= top) {
            return null;
        }
        return new LytRect(left, top, right - left, bottom - top);
    }

    private static int ceilDiv(int value, int divisor) {
        return Math.floorDiv(value + divisor - 1, divisor);
    }
}
