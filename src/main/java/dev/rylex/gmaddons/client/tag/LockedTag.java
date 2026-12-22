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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class LockedTag extends BlockTagCompiler {

    private enum Mode {
        BOX,
        SPOILER,
        OBFUSCATE,
        HIDDEN
    }

    @Override
    public Set<String> getTagNames() {
        return Set.of("Locked");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        List<ResourceLocation> advancements;
        try {
            advancements = Gate.ids(Attrs.string(compiler, el, "advancement"));
        } catch (IllegalArgumentException e) {
            parent.appendError(compiler, e.getMessage(), el);
            return;
        }
        String stage = Attrs.string(compiler, el, "stage");
        Gate.Require require = Attrs.choice(compiler, parent, el, "require", Gate.Require.class, Gate.Require.ALL);
        Gate gate = new Gate(advancements, require, stage == null || stage.isBlank() ? null : stage.trim());
        if (gate.isEmpty()) {
            parent.appendError(compiler, "Missing advancement or stage attribute", el);
            return;
        }
        Mode mode = mode(compiler, parent, el);
        if (mode == null) {
            return;
        }

        if (PageLocks.areIgnored(compiler) || isUnlocked(gate)) {
            GmBox content = new GmBox();
            content.setFullWidth(true);
            BoxAttrs.apply(compiler, parent, el, content, true);
            compiler.compileBlockContext(Ui.blocks(compiler, el.children()), content);
            BoxAttrs.finishChildren(content);
            parent.append(content);
            return;
        }

        LockWatch.watch(compiler.getPageId(), gate);
        String hint = Attrs.string(compiler, el, "hint");
        if (hint == null) {
            hint = defaultHint(gate);
        }

        switch (mode) {
            case HIDDEN -> {}
            case SPOILER -> {
                SpoilerTag.Spoiler cover =
                        new SpoilerTag.Spoiler(new ConstantColor(0xFF2B2B2B), new ConstantColor(0xFF2B2B2B));
                cover.setFullWidth(true);
                BoxAttrs.apply(compiler, parent, el, cover, true);
                cover.setTooltip(new TextTooltip(Ui.wrap(hint, 200)));
                compiler.compileBlockContext(Ui.blocks(compiler, el.children()), cover);
                BoxAttrs.finishChildren(cover);
                parent.append(cover);
            }
            case OBFUSCATE -> {
                Obscured obscured = new Obscured();
                obscured.setFullWidth(true);
                BoxAttrs.apply(compiler, parent, el, obscured, true);
                obscured.setTooltip(new TextTooltip(Ui.wrap(hint, 200)));
                compiler.compileBlockContext(Ui.blocks(compiler, el.children()), obscured);
                BoxAttrs.finishChildren(obscured);
                obscured.hideScenes();
                parent.append(obscured);
            }
            case BOX -> {
                GmBox box = lockedBox(gate, hint);
                BoxAttrs.apply(compiler, parent, el, box, true);
                parent.append(box);
            }
        }
    }

    private static Mode mode(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        String value = Attrs.string(compiler, el, "mode");
        if (value == null) {
            return Boolean.TRUE.equals(Attrs.flag(compiler, parent, el, "hidden")) ? Mode.HIDDEN : Mode.BOX;
        }
        try {
            return Mode.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            parent.appendError(compiler, "mode must be box, spoiler, obfuscate or hidden, not \"" + value + "\"", el);
            return null;
        }
    }

    private static String defaultHint(Gate gate) {
        List<ResourceLocation> missing = missing(gate);
        if (missing.isEmpty()) {
            return Ui.translate("gmaddons.locked.stage");
        }
        List<DisplayInfo> known = known(missing);
        if (missing.size() == 1) {
            return known.isEmpty()
                    ? Ui.translate("gmaddons.locked.unknown")
                    : Ui.translate(
                            "gmaddons.locked.requires",
                            known.getFirst().getTitle().getString());
        }
        boolean any = gate.require() == Gate.Require.ANY;
        if (known.isEmpty()) {
            return Ui.translate(any ? "gmaddons.locked.unknown_any" : "gmaddons.locked.unknown_all");
        }
        List<String> names = new ArrayList<>();
        known.forEach(display -> names.add(display.getTitle().getString()));
        if (known.size() < missing.size()) {
            names.add(Ui.translate("gmaddons.locked.unknown_more", missing.size() - known.size()));
        }
        return Ui.translate(
                any ? "gmaddons.locked.requires_any" : "gmaddons.locked.requires_all", String.join(", ", names));
    }

    private static List<DisplayInfo> known(List<ResourceLocation> advancements) {
        List<DisplayInfo> known = new ArrayList<>();
        for (ResourceLocation id : advancements) {
            AdvancementHolder holder = holder(id);
            DisplayInfo display = holder != null ? holder.value().display().orElse(null) : null;
            if (display != null && !display.isHidden()) {
                known.add(display);
            }
        }
        return known;
    }

    static GmBox lockedBox(Gate gate, String customHint) {
        String hint = customHint != null ? customHint : defaultHint(gate);
        List<ResourceLocation> missing = missing(gate);
        List<DisplayInfo> known = known(missing);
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

        box.append(GmIcon.item(
                known.isEmpty()
                        ? new ItemStack(Items.BARRIER)
                        : known.getFirst().getIcon(),
                16));
        GmBox text = new GmBox();
        text.setGrow(1);
        text.setFullWidth(true);
        text.setGap(2);
        text.append(Ui.text(
                Ui.translate("gmaddons.locked.title"),
                TextStyle.builder().bold(true).build()));
        text.append(Ui.text(
                hint, TextStyle.builder().color(new ConstantColor(0xFFA0A0A0)).build()));
        box.append(text);
        List<Component> tooltip = new ArrayList<>();
        for (DisplayInfo display : known) {
            String description = display.getDescription().getString();
            tooltip.addAll(Ui.wrap(
                    missing.size() == 1 ? description : display.getTitle().getString() + ": " + description, 200));
        }
        if (!tooltip.isEmpty()) {
            box.setTooltip(new TextTooltip(tooltip));
        }
        return box;
    }

    static List<ResourceLocation> missing(Gate gate) {
        return gate.missing(LockedTag::isDone);
    }

    static boolean isUnlocked(Gate gate) {
        return missing(gate).isEmpty() && hasStage(gate.stage());
    }

    private static boolean hasStage(String stage) {
        return stage == null || Stages.has(Minecraft.getInstance().player, stage);
    }

    private static AdvancementHolder holder(ResourceLocation id) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.getAdvancements().get(id);
    }

    private static boolean isDone(ResourceLocation id) {
        AdvancementHolder holder = holder(id);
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
