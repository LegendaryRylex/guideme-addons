package dev.rylex.gmaddons.client.tag;

import guideme.color.ConstantColor;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.GuidePageTexture;
import guideme.style.TextStyle;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;

public final class CardTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Card");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        GmBox card = new GmBox();
        card.setBorder(Ui.line(Ui.BORDER, 1));
        card.setHoverBorderColor(Ui.ACCENT);
        card.setHoverBackground(new ConstantColor(0x14FFFFFF));
        card.setMarginTop(5);
        card.setMarginBottom(5);
        BoxAttrs.apply(compiler, parent, el, card, true);

        String href = Attrs.string(compiler, el, "href");
        if (href != null) {
            Consumer<guideme.ui.GuideUiHost> action = Links.resolve(compiler, parent, el, href);
            card.setOnClick(action);
        }

        String image = Attrs.string(compiler, el, "image");
        if (image != null) {
            GuidePageTexture texture = BoxAttrs.loadTexture(compiler, parent, el, "image", image);
            if (texture != null) {
                GmImage header = new GmImage(0, 0);
                header.setFill(true);
                header.setImage(texture.getId(), compiler.loadAsset(texture.getId()));
                card.append(header);
            }
        }

        GmBox inner = new GmBox();
        inner.setFullWidth(true);
        inner.setPadding(Attrs.integer(compiler, parent, el, "innerPadding", 6, 0));
        inner.setGap(3);

        String title = Attrs.string(compiler, el, "title");
        ItemStack icon = Ui.item(compiler, parent, el, "icon");
        if (title != null || icon != null) {
            GmBox heading = new GmBox();
            heading.setDirection(GmBox.Direction.ROW);
            heading.setAlign(GmBox.Align.CENTER);
            heading.setGap(4);
            heading.setFullWidth(true);
            if (icon != null) {
                heading.append(GmIcon.item(icon, 16));
            }
            if (title != null) {
                heading.append(Ui.text(title, TextStyle.builder().bold(true).build()));
            }
            inner.append(heading);
        }

        GmBox body = new GmBox();
        body.setFullWidth(true);
        Ui.compileContent(compiler, el, body);
        if (!body.getChildren().isEmpty()) {
            inner.append(body);
        }
        card.append(inner);
        parent.append(card);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        String title = Attrs.string(el, "title");
        if (title != null) {
            sink.appendText(el, title);
        }
        indexer.indexContent(el.children(), sink);
    }
}
