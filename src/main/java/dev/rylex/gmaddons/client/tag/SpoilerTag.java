package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytNode;
import guideme.document.interaction.TextTooltip;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.RenderContext;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

public final class SpoilerTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Spoiler");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        int key = PageState.key(el, "Spoiler");
        boolean revealed = PageState.get(compiler, key, 0) == 1;
        ColorValue cover = Ui.or(Attrs.color(compiler, parent, el, "cover"), new ConstantColor(0xFF2B2B2B));
        ColorValue hoverCover = Ui.or(Attrs.color(compiler, parent, el, "hoverCover"), new ConstantColor(0xFF3C3C3C));

        Spoiler spoiler = new Spoiler(revealed ? null : cover, hoverCover);
        spoiler.setFullWidth(false);
        spoiler.setPaddingLeft(1);
        spoiler.setPaddingRight(1);
        BoxAttrs.apply(compiler, parent, el, spoiler, false);
        if (!revealed) {
            ResourceLocation pageId = compiler.getPageId();
            spoiler.setOnClick(Links.withSound(host -> {
                PageState.set(pageId, key, 1);
                host.reloadPage();
            }));
            spoiler.setTooltip(new TextTooltip(Ui.translate("gmaddons.spoiler.reveal")));
        }
        Ui.compileContent(compiler, el, spoiler);
        parent.append(spoiler);
    }

    private static final class Spoiler extends GmBox {
        private final ColorValue cover;
        private final ColorValue hoverCover;

        private Spoiler(ColorValue cover, ColorValue hoverCover) {
            this.cover = cover;
            this.hoverCover = hoverCover;
        }

        @Override
        public void renderBatch(RenderContext context, MultiBufferSource buffers) {
            if (cover == null) {
                super.renderBatch(context, buffers);
            }
        }

        @Override
        public void render(RenderContext context) {
            if (cover == null) {
                super.render(context);
                return;
            }
            context.fillRect(getBounds(), isHovered() ? hoverCover : cover);
        }

        @Override
        public LytNode pickNode(int x, int y) {
            if (cover == null) {
                return super.pickNode(x, y);
            }
            return getBounds().contains(x, y) ? this : null;
        }
    }
}
