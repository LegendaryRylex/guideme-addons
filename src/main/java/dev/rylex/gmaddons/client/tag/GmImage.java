package dev.rylex.gmaddons.client.tag;

import guideme.color.ConstantColor;
import guideme.document.LytRect;
import guideme.document.block.LytImage;
import guideme.layout.LayoutContext;
import guideme.render.GuidePageTexture;
import guideme.render.RenderContext;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;

final class GmImage extends LytImage {
    private static final long MILLIS_PER_TICK = 50;

    private final int width;
    private final int height;
    private boolean fill;
    private int frames = 1;
    private int frameTime = 1;
    private GuidePageTexture strip;

    GmImage(int width, int height) {
        this.width = Math.max(0, width);
        this.height = Math.max(0, height);
    }

    void setFill(boolean fill) {
        this.fill = fill;
    }

    void setAnimation(int frames, int frameTime) {
        this.frames = Math.max(1, frames);
        this.frameTime = Math.max(1, frameTime);
    }

    @Override
    public void setImage(ResourceLocation id, byte[] imageData) {
        super.setImage(id, imageData);
        strip = GuidePageTexture.load(id, imageData);
    }

    @Override
    protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
        LytRect natural = super.computeLayout(context, x, y, Integer.MAX_VALUE);
        int w = Math.max(1, natural.width());
        int h = Math.max(1, natural.height() / frames);
        if (fill && availableWidth > 0) {
            h = Math.max(1, Math.round(h * (float) availableWidth / w));
            w = availableWidth;
        } else if (width > 0 && height > 0) {
            w = width;
            h = height;
        } else if (width > 0) {
            h = Math.max(1, Math.round(h * (float) width / w));
            w = width;
        } else if (height > 0) {
            w = Math.max(1, Math.round(w * (float) height / h));
            h = height;
        }
        if (availableWidth > 0 && w > availableWidth) {
            h = Math.max(1, Math.round(h * (float) availableWidth / w));
            w = availableWidth;
        }
        return new LytRect(x, y, w, h);
    }

    @Override
    public void render(RenderContext context) {
        if (frames <= 1 || strip == null) {
            super.render(context);
            return;
        }
        int frame = (int) ((Util.getMillis() / (MILLIS_PER_TICK * frameTime)) % frames);
        float v0 = frame / (float) frames;
        float v1 = (frame + 1) / (float) frames;
        context.fillTexturedRect(
                getBounds(),
                strip.use(),
                ConstantColor.WHITE,
                ConstantColor.WHITE,
                ConstantColor.WHITE,
                ConstantColor.WHITE,
                0f,
                v0,
                1f,
                v1);
    }
}
