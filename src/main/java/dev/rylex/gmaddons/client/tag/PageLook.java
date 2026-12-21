package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.Gmaddons;
import dev.rylex.gmaddons.client.look.Background;
import dev.rylex.gmaddons.client.look.Looks;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ResourceLocationException;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

public final class PageLook {
    private PageLook() {}

    public static void apply(PageCompiler compiler, LytDocument document) {
        ThemeStyle style = ThemeState.style(compiler);
        Map<String, String> page = style.page();
        if (page.isEmpty()) {
            return;
        }
        Background background = Looks.background(
                page,
                value -> color(compiler, value),
                src -> image(compiler, src),
                (name, value) -> warn(style, name, value));
        ColorValue textColor = color(compiler, style, "color", page.get("color"));
        ValueParser.Length maxWidth = length(style, "maxWidth", page.get("maxWidth"));
        int[] padding = edges(style, page.get("padding"));
        if (background.isEmpty() && textColor == null && maxWidth == null && padding == null) {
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

    private static ColorValue color(PageCompiler compiler, ThemeStyle style, String name, String value) {
        if (value == null) {
            return null;
        }
        String text = value.trim();
        if (text.startsWith("#")) {
            try {
                return new ConstantColor(ValueParser.hexColor(text));
            } catch (IllegalArgumentException e) {
                warn(style, name, value);
                return null;
            }
        }
        ColorValue color = SymbolicColorResolver.resolve(compiler, text);
        if (color == null) {
            warn(style, name, value);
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
            warn(style, name, value);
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
            warn(style, "padding", value);
            return null;
        }
    }

    private static void warn(ThemeStyle style, String name, String value) {
        Gmaddons.LOGGER.warn("Theme style {} has an invalid page {}: \"{}\"", style.name(), name, value);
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
