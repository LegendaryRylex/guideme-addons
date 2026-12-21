package dev.rylex.gmaddons.client.tag;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.GuidePageTexture;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class IconTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Icon");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        int size = Attrs.integer(compiler, parent, el, "size", 9, 1);
        int width = Attrs.integer(compiler, parent, el, "width", size, 1);
        int height = Attrs.integer(compiler, parent, el, "height", size, 1);
        String sprite = Attrs.string(compiler, el, "sprite");
        String src = Attrs.string(compiler, el, "src");
        GmIcon icon = null;
        if (sprite != null) {
            ResourceLocation id = ResourceLocation.tryParse(sprite.trim());
            if (id == null) {
                parent.appendError(compiler, "sprite is not a valid id: \"" + sprite + "\"", el);
                return;
            }
            icon = GmIcon.sprite(id, width, height);
        } else if (src != null) {
            GuidePageTexture texture = BoxAttrs.loadTexture(compiler, parent, el, "src", src);
            if (texture == null) {
                return;
            }
            icon = GmIcon.texture(texture, width, height);
        } else {
            ItemStack item = Ui.item(compiler, parent, el, "item");
            if (item == null) {
                if (Attrs.string(compiler, el, "item") == null) {
                    parent.appendError(compiler, "Icon needs a sprite, src or item attribute", el);
                }
                return;
            }
            icon = GmIcon.item(item, size);
        }
        parent.append(icon);
    }
}
