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
import java.util.Locale;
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
        String advancement = Attrs.string(compiler, el, "advancement");
        String stage = Attrs.string(compiler, el, "stage");
        boolean hasAdvancement = advancement != null && !advancement.isBlank();
        boolean hasStage = stage != null && !stage.isBlank();
        if (!hasAdvancement && !hasStage) {
            parent.appendError(compiler, "Missing advancement or stage attribute", el);
            return;
        }
        ResourceLocation id = null;
        if (hasAdvancement) {
            id = ResourceLocation.tryParse(advancement.trim());
            if (id == null) {
                parent.appendError(compiler, "advancement is not a valid id: \"" + advancement + "\"", el);
                return;
            }
        }
        Mode mode = mode(compiler, parent, el);
        if (mode == null) {
            return;
        }

        AdvancementHolder holder = hasAdvancement ? holder(id) : null;
        boolean advancementDone = !hasAdvancement || isDone(holder);
        String stageName = hasStage ? stage.trim() : null;
        boolean unlocked = advancementDone && hasStage(stageName);
        if (!unlocked) {
            LockWatch.watch(compiler.getPageId(), id, stageName);
        }
        if (unlocked) {
            GmBox content = new GmBox();
            content.setFullWidth(true);
            BoxAttrs.apply(compiler, parent, el, content, true);
            compiler.compileBlockContext(Ui.blocks(compiler, el.children()), content);
            BoxAttrs.finishChildren(content);
            parent.append(content);
            return;
        }

        DisplayInfo display = holder != null ? holder.value().display().orElse(null) : null;
        boolean known = display != null && !display.isHidden();
        String hint = Attrs.string(compiler, el, "hint");
        if (hint == null) {
            hint = defaultHint(advancementDone, known, display);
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
                GmBox box = lockedBox(display, known, hint);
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

    private static String defaultHint(boolean advancementDone, boolean known, DisplayInfo display) {
        if (advancementDone) {
            return Ui.translate("gmaddons.locked.stage");
        }
        return known
                ? Ui.translate("gmaddons.locked.requires", display.getTitle().getString())
                : Ui.translate("gmaddons.locked.unknown");
    }

    static GmBox lockedBox(ResourceLocation advancement, String hint) {
        AdvancementHolder holder = advancement != null ? holder(advancement) : null;
        boolean advancementDone = advancement == null || isDone(holder);
        DisplayInfo display = holder != null ? holder.value().display().orElse(null) : null;
        boolean known = display != null && !display.isHidden();
        return lockedBox(display, known, hint != null ? hint : defaultHint(advancementDone, known, display));
    }

    private static GmBox lockedBox(DisplayInfo display, boolean known, String hint) {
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
        text.append(Ui.text(
                hint, TextStyle.builder().color(new ConstantColor(0xFFA0A0A0)).build()));
        box.append(text);
        if (known) {
            box.setTooltip(new TextTooltip(Ui.wrap(display.getDescription().getString(), 200)));
        }
        return box;
    }

    static boolean isUnlocked(ResourceLocation advancement, String stage) {
        return (advancement == null || isDone(holder(advancement))) && hasStage(stage);
    }

    private static boolean hasStage(String stage) {
        return stage == null || Stages.has(Minecraft.getInstance().player, stage);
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
