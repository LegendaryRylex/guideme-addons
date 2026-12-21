package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.ConstantColor;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.TextStyle;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class CalloutTag extends BlockTagCompiler {
    enum Kind {
        NOTE(0xFF5599FF, "minecraft:book"),
        TIP(0xFF55CC66, "minecraft:glowstone_dust"),
        WARNING(0xFFFFAA33, "minecraft:gunpowder"),
        DANGER(0xFFFF5555, "minecraft:tnt");

        final int color;
        final String icon;

        Kind(int color, String icon) {
            this.color = color;
            this.icon = icon;
        }

        String titleKey() {
            return "gmaddons.callout." + name().toLowerCase(Locale.ROOT);
        }
    }

    private static final String CLOSED = "\u25B6";
    private static final String OPEN = "\u25BC";

    @Override
    public Set<String> getTagNames() {
        return Set.of("Callout");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        Kind kind = Attrs.choice(compiler, parent, el, "type", Kind.class, Kind.NOTE);
        ColorValue accent = Ui.or(Attrs.color(compiler, parent, el, "color"), new ConstantColor(kind.color));
        int tint = (accent instanceof ConstantColor constant ? constant.resolve(null) : kind.color) & 0x00FFFFFF;

        GmBox box = new GmBox();
        box.setFullWidth(true);
        box.setMarginTop(5);
        box.setMarginBottom(5);
        box.setPaddingTop(4);
        box.setPaddingBottom(4);
        box.setPaddingLeft(6);
        box.setPaddingRight(6);
        box.setGap(3);
        box.setBorderLeft(Ui.line(accent, 3));
        box.setBackground(new ConstantColor(0x26000000 | tint));
        BoxAttrs.apply(compiler, parent, el, box, true);

        String title = Attrs.string(compiler, el, "title");
        if (title == null) {
            title = Ui.translate(kind.titleKey());
        }
        boolean startsCollapsed = Boolean.TRUE.equals(Attrs.flag(compiler, parent, el, "collapsed"));
        boolean collapsible = startsCollapsed || Boolean.TRUE.equals(Attrs.flag(compiler, parent, el, "collapsible"));
        int key = PageState.key(el, "Callout");
        boolean open = !collapsible || PageState.get(compiler, key, startsCollapsed ? 0 : 1) == 1;
        GmBox heading = new GmBox();
        heading.setDirection(GmBox.Direction.ROW);
        heading.setAlign(GmBox.Align.CENTER);
        heading.setGap(4);
        heading.setFullWidth(true);
        if (collapsible) {
            heading.append(Ui.text(
                    open ? OPEN : CLOSED, TextStyle.builder().color(accent).build()));
        }
        ItemStack icon = icon(compiler, parent, el, kind);
        if (icon != null) {
            heading.append(GmIcon.item(icon, 12));
        }
        if (!title.isEmpty()) {
            heading.append(
                    Ui.text(title, TextStyle.builder().bold(true).color(accent).build()));
        }
        if (collapsible) {
            heading.setHoverBackground(new ConstantColor(0x14FFFFFF));
            Ui.reloadOnClick(heading, compiler.getPageId(), key, open ? 0 : 1);
        }
        if (!heading.getChildren().isEmpty()) {
            box.append(heading);
        }

        if (open) {
            GmBox body = new GmBox();
            body.setFullWidth(true);
            Ui.compileContent(compiler, el, body);
            box.append(body);
        }
        parent.append(box);
    }

    private static ItemStack icon(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el, Kind kind) {
        String value = Attrs.string(compiler, el, "icon");
        if (value != null && value.trim().equals("none")) {
            return null;
        }
        if (value != null) {
            return Ui.item(compiler, parent, el, "icon");
        }
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(kind.icon)));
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
