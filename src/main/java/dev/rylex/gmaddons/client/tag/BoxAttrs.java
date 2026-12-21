package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.client.look.Background;
import guideme.color.ColorValue;
import guideme.compiler.IdUtils;
import guideme.compiler.PageCompiler;
import guideme.document.LytErrorSink;
import guideme.document.block.LytBlock;
import guideme.document.block.LytNode;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.GuidePageTexture;
import guideme.style.BorderStyle;
import guideme.style.TextAlignment;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

final class BoxAttrs {
    private BoxAttrs() {}

    static void apply(
            PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, GmBox box, boolean fullWidthByDefault) {
        int[] padding = Attrs.edges(compiler, sink, el, "padding");
        if (padding != null) {
            box.setPaddingTop(padding[0]);
            box.setPaddingRight(padding[1]);
            box.setPaddingBottom(padding[2]);
            box.setPaddingLeft(padding[3]);
        }
        int[] margin = Attrs.marginEdges(compiler, sink, el, "margin");
        if (margin != null) {
            boolean autoLeft = margin[3] == ValueParser.AUTO;
            boolean autoRight = margin[1] == ValueParser.AUTO;
            box.setMarginTop(Math.max(0, margin[0]));
            box.setMarginRight(Math.max(0, margin[1]));
            box.setMarginBottom(Math.max(0, margin[2]));
            box.setMarginLeft(Math.max(0, margin[3]));
            if (autoLeft && autoRight) {
                box.setCentered(true);
                box.setFullWidth(false);
            } else if (autoLeft) {
                box.setPushedRight(true);
                box.setFullWidth(false);
            }
        }

        BorderStyle border = Attrs.border(compiler, sink, el, "border");
        if (border != null) {
            box.setBorder(border);
        }
        side(compiler, sink, el, "borderTop", box::setBorderTop);
        side(compiler, sink, el, "borderRight", box::setBorderRight);
        side(compiler, sink, el, "borderBottom", box::setBorderBottom);
        side(compiler, sink, el, "borderLeft", box::setBorderLeft);

        backgrounds(compiler, sink, el, box.fill());
        ifSet(Attrs.color(compiler, sink, el, "hoverBackground"), box::setHoverBackground);
        ifSet(Attrs.color(compiler, sink, el, "hoverBorder"), box::setHoverBorderColor);
        ifSet(Attrs.flag(compiler, sink, el, "panel"), box::setPanel);

        box.setGap(Attrs.integer(compiler, sink, el, "gap", box.getGap(), 0));
        if (has(compiler, el, "rowGap")) {
            box.setRowGap(Attrs.integer(compiler, sink, el, "rowGap", -1, 0));
        }
        ifSet(Attrs.length(compiler, sink, el, "width"), box::setWidth);
        ifSet(Attrs.length(compiler, sink, el, "maxWidth"), box::setMaxWidth);
        box.setGrow(Attrs.integer(compiler, sink, el, "grow", box.getGrow(), 0));
        if (has(compiler, el, "direction")) {
            box.setDirection(
                    Attrs.choice(compiler, sink, el, "direction", GmBox.Direction.class, GmBox.Direction.COLUMN));
        }
        if (has(compiler, el, "justify")) {
            box.setJustify(Attrs.choice(compiler, sink, el, "justify", GmBox.Justify.class, GmBox.Justify.START));
        }
        if (has(compiler, el, "alignItems")) {
            box.setAlign(Attrs.choice(compiler, sink, el, "alignItems", GmBox.Align.class, GmBox.Align.START));
        }
        ifSet(Attrs.flag(compiler, sink, el, "wrap"), box::setWrap);

        Boolean fullWidth = Attrs.flag(compiler, sink, el, "fullWidth");
        box.setFullWidthSetting(fullWidth);
        if (fullWidth != null) {
            box.setFullWidth(fullWidth);
        } else {
            box.setFullWidth(fullWidthByDefault && !box.hasWidth());
        }

        TextAlignment alignment = Attrs.alignment(compiler, sink, el, "align");
        if (alignment != null) {
            box.modifyStyle(style -> style.alignment(alignment));
        }
    }

    private static boolean has(PageCompiler compiler, MdxJsxElementFields el, String name) {
        return Attrs.string(compiler, el, name) != null;
    }

    private static <T> void ifSet(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    static void finishChildren(GmBox box) {
        trimEdgeMargins(box.getChildren());
        if (!box.isRow()) {
            return;
        }
        for (LytNode child : box.getChildren()) {
            if (child instanceof GmBox childBox) {
                if (childBox.getGrow() > 0) {
                    childBox.setFullWidth(true);
                } else if (childBox.getFullWidthSetting() == null) {
                    childBox.setFullWidth(false);
                }
            }
        }
    }

    static GuidePageTexture loadTexture(
            PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name, String src) {
        ResourceLocation imageId;
        try {
            imageId = IdUtils.resolveLink(src.trim(), compiler.getPageId());
        } catch (ResourceLocationException e) {
            sink.appendError(compiler, "Invalid " + name + ": " + src, el);
            return null;
        }
        byte[] content = compiler.loadAsset(imageId);
        if (content == null) {
            sink.appendError(compiler, "Missing " + name + ": " + src, el);
            return null;
        }
        return GuidePageTexture.load(imageId, content);
    }

    static void backgrounds(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, Background fill) {
        ifSet(Attrs.color(compiler, sink, el, "background"), fill::setColor);
        String gradient = Attrs.string(compiler, el, "gradient");
        if (gradient != null) {
            try {
                ValueParser.Gradient parsed = ValueParser.gradient(gradient);
                ColorValue[] stops = new ColorValue[parsed.colours().size()];
                boolean valid = true;
                for (int i = 0; i < stops.length; i++) {
                    stops[i] = Attrs.parseColor(
                            compiler, sink, el, "gradient", parsed.colours().get(i));
                    valid &= stops[i] != null;
                }
                if (valid) {
                    fill.setGradient(stops, parsed.horizontal());
                }
            } catch (IllegalArgumentException e) {
                sink.appendError(
                        compiler,
                        "gradient " + e.getMessage() + ", like \"#303030 #101010\" or \"to right #A0 #B0 #C0\"",
                        el);
            }
        }
        String src = Attrs.string(compiler, el, "backgroundImage");
        if (src != null) {
            fill.setImage(loadTexture(compiler, sink, el, "backgroundImage", src));
        }
        String sprite = Attrs.string(compiler, el, "backgroundSprite");
        if (sprite != null) {
            ResourceLocation spriteId = ResourceLocation.tryParse(sprite.trim());
            if (spriteId == null) {
                sink.appendError(compiler, "backgroundSprite is not a valid id: \"" + sprite + "\"", el);
            } else {
                fill.setSprite(spriteId);
            }
        }
        String repeat = Attrs.string(compiler, el, "backgroundRepeat");
        if (repeat != null) {
            try {
                fill.setRepeat(Background.Repeat.parse(repeat));
            } catch (IllegalArgumentException e) {
                sink.appendError(compiler, "backgroundRepeat " + e.getMessage(), el);
            }
        }
        String size = Attrs.string(compiler, el, "backgroundSize");
        if (size != null) {
            try {
                fill.setSize(ValueParser.backgroundSize(size));
            } catch (IllegalArgumentException e) {
                sink.appendError(compiler, "backgroundSize " + e.getMessage(), el);
            }
        }
        String position = Attrs.string(compiler, el, "backgroundPosition");
        if (position != null) {
            try {
                fill.setPosition(ValueParser.position(position));
            } catch (IllegalArgumentException e) {
                sink.appendError(compiler, "backgroundPosition " + e.getMessage(), el);
            }
        }
    }

    private static void side(
            PageCompiler compiler,
            LytErrorSink sink,
            MdxJsxElementFields el,
            String name,
            Consumer<BorderStyle> setter) {
        BorderStyle style = Attrs.border(compiler, sink, el, name);
        if (style != null) {
            setter.accept(style);
        }
    }

    private static void trimEdgeMargins(List<? extends LytNode> children) {
        if (children.isEmpty()) {
            return;
        }
        if (children.getFirst() instanceof LytBlock first) {
            first.setMarginTop(0);
        }
        if (children.getLast() instanceof LytBlock last) {
            last.setMarginBottom(0);
        }
    }
}
