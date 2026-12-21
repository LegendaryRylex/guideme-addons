package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.block.LytBlockContainer;
import guideme.layout.LayoutContext;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.RenderContext;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

public final class AudioTag extends BlockTagCompiler {
    private static final int ICON_SIZE = 9;
    private static final int ICON_ONLY_PADDING = 4;

    @Override
    public Set<String> getTagNames() {
        return Set.of("Audio");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        String sound = Attrs.string(compiler, el, "sound");
        if (sound == null || sound.isBlank()) {
            parent.appendError(compiler, "Missing sound attribute", el);
            return;
        }
        ResourceLocation id = ResourceLocation.tryParse(sound.trim());
        if (id == null) {
            parent.appendError(compiler, "sound is not a valid id: \"" + sound + "\"", el);
            return;
        }
        if (Minecraft.getInstance().getSoundManager().getSoundEvent(id) == null) {
            parent.appendError(compiler, "No sound named \"" + id + "\" in any sounds.json", el);
            return;
        }
        float volume = Attrs.decimal(compiler, parent, el, "volume", 1f);
        float pitch = Attrs.decimal(compiler, parent, el, "pitch", 1f);
        if (volume < 0 || pitch <= 0) {
            parent.appendError(compiler, "volume must be at least 0 and pitch above 0", el);
            return;
        }

        AudioPlayback.Player player =
                AudioPlayback.player(compiler.getPageId(), PageState.key(el, "audio:" + id), id, volume, pitch);
        ColorValue textColor = ButtonTag.textColor(compiler, parent, el);
        GmBox button = ButtonTag.styled(compiler, parent, el, textColor);
        button.setOnClick(host -> player.toggle());
        button.append(new PlayIcon(player, textColor));
        if (el.children().isEmpty()) {
            if (Attrs.string(compiler, el, "padding") == null) {
                button.setPaddingLeft(ICON_ONLY_PADDING);
                button.setPaddingRight(ICON_ONLY_PADDING);
            }
        } else {
            GmBox label = new GmBox();
            label.setFullWidth(false);
            Ui.compileContent(compiler, el, label);
            button.append(label);
        }
        parent.append(button);
    }

    private static final class PlayIcon extends LytBlock {
        private final AudioPlayback.Player player;
        private final ColorValue color;

        private PlayIcon(AudioPlayback.Player player, ColorValue color) {
            this.player = player;
            this.color = color;
        }

        @Override
        protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
            return new LytRect(x, y, ICON_SIZE, ICON_SIZE);
        }

        @Override
        protected void onLayoutMoved(int deltaX, int deltaY) {}

        @Override
        public void renderBatch(RenderContext context, MultiBufferSource buffers) {}

        @Override
        public void render(RenderContext context) {
            LytRect area = getBounds();
            if (player.isPlaying()) {
                context.fillRect(new LytRect(area.x() + 1, area.y() + 1, ICON_SIZE - 2, ICON_SIZE - 2), color);
                return;
            }
            for (int row = 0; row < ICON_SIZE; row++) {
                int half = Math.min(row, ICON_SIZE - 1 - row);
                int width = Math.round((half + 0.5f) * 1.75f);
                context.fillRect(new LytRect(area.x() + 1, area.y() + row, width, 1), color);
            }
        }
    }
}
