package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.IdUtils;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.FlowTagCompiler;
import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.block.LytBox;
import guideme.document.flow.InlineBlockAlignment;
import guideme.document.flow.LytFlowInlineBlock;
import guideme.document.flow.LytFlowParent;
import guideme.layout.LayoutContext;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.TextAlignment;
import guideme.style.TextStyle;
import java.util.Locale;
import java.util.Set;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

public final class ImageTag extends FlowTagCompiler {
    private static final ConstantColor CAPTION = new ConstantColor(0xFFA0A0A0);

    @Override
    public Set<String> getTagNames() {
        return Set.of("Image");
    }

    @Override
    protected void compile(PageCompiler compiler, LytFlowParent parent, MdxJsxElementFields el) {
        String src = Attrs.string(compiler, el, "src");
        if (src == null) {
            parent.appendError(compiler, "Missing src attribute", el);
            return;
        }

        InlineBlockAlignment alignment;
        String floatValue = Attrs.string(compiler, el, "float");
        switch (floatValue == null ? "none" : floatValue.trim().toLowerCase(Locale.ROOT)) {
            case "none" -> alignment = InlineBlockAlignment.INLINE;
            case "left" -> alignment = InlineBlockAlignment.FLOAT_LEFT;
            case "right" -> alignment = InlineBlockAlignment.FLOAT_RIGHT;
            default -> {
                parent.appendError(compiler, "float must be left, right or none", el);
                return;
            }
        }

        ResourceLocation imageId;
        try {
            imageId = IdUtils.resolveLink(src, compiler.getPageId());
        } catch (ResourceLocationException e) {
            parent.appendError(compiler, "Invalid image src: " + src, el);
            return;
        }
        byte[] content = compiler.loadAsset(imageId);
        if (content == null) {
            parent.appendError(compiler, "Missing image: " + src, el);
            return;
        }

        GmImage image = new GmImage(
                Attrs.integer(compiler, parent, el, "width", 0, 0),
                Attrs.integer(compiler, parent, el, "height", 0, 0));
        image.setAnimation(
                Attrs.integer(compiler, parent, el, "frames", 1, 1),
                Attrs.integer(compiler, parent, el, "frametime", 1, 1));
        String title = Attrs.string(compiler, el, "title");
        if (title != null) {
            image.setTitle(title);
        }
        image.setImage(imageId, content);
        if (alignment == InlineBlockAlignment.FLOAT_LEFT) {
            image.setMarginRight(5);
            image.setMarginBottom(5);
        } else if (alignment == InlineBlockAlignment.FLOAT_RIGHT) {
            image.setMarginLeft(5);
            image.setMarginBottom(5);
        }

        LytFlowInlineBlock inline = new LytFlowInlineBlock();
        String caption = Attrs.string(compiler, el, "caption");
        if (caption != null && !caption.isBlank()) {
            ColorValue color = Ui.or(Attrs.color(compiler, parent, el, "captionColor"), CAPTION);
            inline.setBlock(new Figure(
                    image,
                    Ui.text(
                            caption,
                            TextStyle.builder()
                                    .color(color)
                                    .italic(true)
                                    .fontScale(0.85f)
                                    .alignment(TextAlignment.CENTER)
                                    .build())));
        } else {
            inline.setBlock(image);
        }
        inline.setAlignment(alignment);
        parent.append(inline);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        String title = Attrs.string(el, "title");
        if (title != null) {
            sink.appendText(el, title);
        }
        String caption = Attrs.string(el, "caption");
        if (caption != null) {
            sink.appendText(el, caption);
        }
    }

    private static final class Figure extends LytBox {
        private static final int SPACING = 2;
        private final LytBlock image;
        private final LytBlock caption;

        private Figure(LytBlock image, LytBlock caption) {
            this.image = image;
            this.caption = caption;
            append(image);
            append(caption);
        }

        @Override
        protected LytRect computeBoxLayout(LayoutContext context, int x, int y, int availableWidth) {
            LytRect picture = image.layout(context, x, y, availableWidth);
            LytRect text = caption.layout(context, x, picture.bottom() + SPACING, Math.max(1, picture.width()));
            return new LytRect(x, y, picture.width(), text.bottom() - y);
        }
    }
}
