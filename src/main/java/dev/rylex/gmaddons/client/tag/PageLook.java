package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.Gmaddons;
import dev.rylex.gmaddons.client.look.Background;
import dev.rylex.gmaddons.client.look.Looks;
import dev.rylex.gmaddons.client.look.RecipeLook;
import dev.rylex.gmaddons.client.theme.ThemeState;
import dev.rylex.gmaddons.client.theme.ThemeStyle;
import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.color.SymbolicColorResolver;
import guideme.compiler.IdUtils;
import guideme.compiler.PageCompiler;
import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.block.LytDocument;
import guideme.document.block.LytHeading;
import guideme.layout.LayoutContext;
import guideme.render.GuidePageTexture;
import guideme.render.RenderContext;
import guideme.style.BorderStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ResourceLocationException;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

public final class PageLook {
    private static final String PAGE = "page";
    private static final String RECIPE = "recipe";

    private PageLook() {}

    public static void apply(PageCompiler compiler, LytDocument document) {
        ThemeStyle style = ThemeState.style(compiler);
        Map<String, String> page = style.page();
        if (page.isEmpty() && style.recipe().isEmpty()) {
            return;
        }
        Background background = Looks.background(
                page,
                value -> color(compiler, value),
                src -> image(compiler, src),
                (name, value) -> warn(style, PAGE, name, value));
        ColorValue textColor = color(compiler, style, PAGE, "color", page.get("color"));
        ValueParser.Length maxWidth = length(style, "maxWidth", page.get("maxWidth"));
        int[] padding = edges(style, page.get("padding"));
        RecipeLook recipeLook = recipeLook(compiler, style);
        if (background.isEmpty() && textColor == null && maxWidth == null && padding == null && recipeLook == null) {
            return;
        }

        List<LytBlock> blocks = new ArrayList<>(document.getBlocks());
        document.clearContent();
        if (!background.isEmpty()) {
            document.append(new PageBackground(background));
        }
        GmBox column = new GmBox();
        column.setFullWidth(maxWidth == null);
        column.setMaxWidth(maxWidth);
        column.setCentered(maxWidth != null);
        if (padding != null) {
            column.setPaddingTop(padding[0]);
            column.setPaddingRight(padding[1]);
            column.setPaddingBottom(padding[2]);
            column.setPaddingLeft(padding[3]);
        }
        if (textColor != null) {
            column.modifyStyle(textStyle -> textStyle.color(textColor));
        }
        column.setRecipeLook(recipeLook);
        boolean titleChecked = false;
        for (LytBlock block : blocks) {
            if (!titleChecked && block instanceof LytHeading heading) {
                titleChecked = true;
                if (heading.getDepth() == 1) {
                    document.append(heading);
                    continue;
                }
            }
            column.append(block);
        }
        document.append(column);
    }

    private static RecipeLook recipeLook(PageCompiler compiler, ThemeStyle style) {
        Map<String, String> values = style.recipe();
        if (values.isEmpty()) {
            return null;
        }
        Background fill = Looks.background(
                values,
                value -> color(compiler, value),
                src -> image(compiler, src),
                (name, value) -> warn(style, RECIPE, name, value));
        BorderStyle border = border(compiler, style, values.get("border"));
        ColorValue text = color(compiler, style, RECIPE, "color", values.get("color"));
        RecipeLook look = new RecipeLook(fill, border, text);
        return look.isEmpty() ? null : look;
    }

    private static BorderStyle border(PageCompiler compiler, ThemeStyle style, String value) {
        if (value == null) {
            return null;
        }
        String[] parts = value.trim().split("\\s+");
        int width = parts.length == 2 && parts[0].matches("\\d{1,3}") ? Integer.parseInt(parts[0]) : -1;
        ColorValue color = width < 0 ? null : color(compiler, parts[1]);
        if (color == null) {
            warn(style, RECIPE, "border", value);
            return null;
        }
        return new BorderStyle(color, width);
    }

    private static ColorValue color(
            PageCompiler compiler, ThemeStyle style, String section, String name, String value) {
        if (value == null) {
            return null;
        }
        ColorValue color = color(compiler, value);
        if (color == null) {
            warn(style, section, name, value);
        }
        return color;
    }

    private static ColorValue color(PageCompiler compiler, String value) {
        String text = value.trim();
        if (text.startsWith("#")) {
            try {
                return new ConstantColor(ValueParser.hexColor(text));
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return SymbolicColorResolver.resolve(compiler, text);
    }

    private static GuidePageTexture image(PageCompiler compiler, String src) {
        ResourceLocation id;
        try {
            id = IdUtils.resolveLink(src.trim(), compiler.getPageId());
        } catch (ResourceLocationException e) {
            return null;
        }
        byte[] content = compiler.loadAsset(id);
        return content == null ? null : GuidePageTexture.load(id, content);
    }

    private static ValueParser.Length length(ThemeStyle style, String name, String value) {
        if (value == null) {
            return null;
        }
        try {
            return ValueParser.length(value);
        } catch (IllegalArgumentException e) {
            warn(style, PAGE, name, value);
            return null;
        }
    }

    private static int[] edges(ThemeStyle style, String value) {
        if (value == null) {
            return null;
        }
        try {
            return ValueParser.edges(value);
        } catch (IllegalArgumentException e) {
            warn(style, PAGE, "padding", value);
            return null;
        }
    }

    private static void warn(ThemeStyle style, String section, String name, String value) {
        Gmaddons.LOGGER.warn("Theme style {} has an invalid {} {}: \"{}\"", style.name(), section, name, value);
    }

    private static final class PageBackground extends LytBlock {
        private final Background fill;

        private PageBackground(Background fill) {
            this.fill = fill;
        }

        @Override
        protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
            return new LytRect(x, y, 0, 0);
        }

        @Override
        protected void onLayoutMoved(int deltaX, int deltaY) {}

        @Override
        public void renderBatch(RenderContext context, MultiBufferSource buffers) {
            LytRect viewport = context.viewport();
            LytRect area = fill.repeats()
                    ? new LytRect(viewport.x(), 0, viewport.width(), Math.max(viewport.bottom(), 1))
                    : viewport;
            fill.paint(context, area, viewport);
        }

        @Override
        public void render(RenderContext context) {}

        @Override
        public boolean isCulled(LytRect viewport) {
            return false;
        }
    }
}
