package dev.rylex.gmaddons.client.tag;

import guideme.color.ConstantColor;
import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.layout.LayoutContext;
import guideme.render.GuidePageTexture;
import guideme.render.RenderContext;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class GmIcon extends LytBlock {
    private final ItemStack item;
    private final ResourceLocation sprite;
    private final GuidePageTexture texture;
    private final int width;
    private final int height;

    private GmIcon(ItemStack item, ResourceLocation sprite, GuidePageTexture texture, int width, int height) {
        this.item = item;
        this.sprite = sprite;
        this.texture = texture;
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
    }

    static GmIcon item(ItemStack item, int size) {
        return new GmIcon(item, null, null, size, size);
    }

    static GmIcon sprite(ResourceLocation sprite, int width, int height) {
        return new GmIcon(null, sprite, null, width, height);
    }

    static GmIcon texture(GuidePageTexture texture, int width, int height) {
        return new GmIcon(null, null, texture, width, height);
    }

    @Override
    protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
        return new LytRect(x, y, width, height);
    }

    @Override
    protected void onLayoutMoved(int deltaX, int deltaY) {}

    @Override
    public void renderBatch(RenderContext context, MultiBufferSource buffers) {}

    @Override
    public void render(RenderContext context) {
        LytRect area = getBounds();
        if (item != null) {
            context.renderItem(item, area.x(), area.y(), area.width(), area.height());
        } else if (sprite != null) {
            context.guiGraphics().blitSprite(sprite, area.x(), area.y(), area.width(), area.height());
        } else if (texture != null) {
            context.fillTexturedRect(area, texture.use(), ConstantColor.WHITE);
        }
    }
}
