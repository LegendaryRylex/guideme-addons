package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.mixin.ClientAdvancementsAccessor;
import guideme.color.ConstantColor;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.document.interaction.TextTooltip;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.TextStyle;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class LockedTag extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("Locked");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        String value = Attrs.string(compiler, el, "advancement");
        if (value == null || value.isBlank()) {
            parent.appendError(compiler, "Missing advancement attribute", el);
            return;
        }
        ResourceLocation id = ResourceLocation.tryParse(value.trim());
        if (id == null) {
            parent.appendError(compiler, "advancement is not a valid id: \"" + value + "\"", el);
            return;
        }
        boolean hidden = Boolean.TRUE.equals(Attrs.flag(compiler, parent, el, "hidden"));

        AdvancementHolder holder = holder(id);
        if (isDone(holder)) {
            GmBox content = new GmBox();
            content.setFullWidth(true);
            BoxAttrs.apply(compiler, parent, el, content, true);
            compiler.compileBlockContext(Ui.blocks(compiler, el.children()), content);
            BoxAttrs.finishChildren(content);
            parent.append(content);
            return;
        }
        if (hidden) {
            return;
        }

        DisplayInfo display = holder != null ? holder.value().display().orElse(null) : null;
        boolean known = display != null && !display.isHidden();

        GmBox box = new GmBox();
        box.setFullWidth(true);
        box.setMarginTop(5);
        box.setMarginBottom(5);
        box.setPadding(6);
        box.setBorder(Ui.line(Ui.BORDER, 1));
        box.setBackground(new ConstantColor(0x20000000));
        box.setDirection(GmBox.Direction.ROW);
        box.setAlign(GmBox.Align.CENTER);
        box.setGap(6);
        box.setWrap(false);

        box.append(GmIcon.item(known ? display.getIcon() : new ItemStack(Items.BARRIER), 16));
        GmBox text = new GmBox();
        text.setGrow(1);
        text.setFullWidth(true);
        text.setGap(2);
        text.append(Ui.text(
                Ui.translate("gmaddons.locked.title"),
                TextStyle.builder().bold(true).build()));
        String hint = Attrs.string(compiler, el, "hint");
        if (hint == null) {
            hint = known
                    ? Ui.translate(
                            "gmaddons.locked.requires", display.getTitle().getString())
                    : Ui.translate("gmaddons.locked.unknown");
        }
        text.append(Ui.text(
                hint, TextStyle.builder().color(new ConstantColor(0xFFA0A0A0)).build()));
        box.append(text);
        if (known) {
            box.setTooltip(new TextTooltip(Ui.wrap(display.getDescription().getString(), 200)));
        }
        BoxAttrs.apply(compiler, parent, el, box, true);
        parent.append(box);
    }

    private static AdvancementHolder holder(ResourceLocation id) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.getAdvancements().get(id);
    }

    private static boolean isDone(AdvancementHolder holder) {
        if (holder == null) {
            return false;
        }
        ClientAdvancements advancements =
                Minecraft.getInstance().getConnection().getAdvancements();
        AdvancementProgress progress =
                ((ClientAdvancementsAccessor) advancements).gmaddons$progress().get(holder);
        return progress != null && progress.isDone();
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {}
}
