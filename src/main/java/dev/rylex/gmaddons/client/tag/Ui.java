package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.color.SymbolicColor;
import guideme.compiler.PageCompiler;
import guideme.compiler.TagCompiler;
import guideme.compiler.tags.FlowTagCompiler;
import guideme.document.LytErrorSink;
import guideme.document.block.LytParagraph;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.mdx.model.MdxJsxFlowElement;
import guideme.libs.mdast.mdx.model.MdxJsxTextElement;
import guideme.libs.mdast.model.MdAstAnyContent;
import guideme.libs.mdast.model.MdAstBreak;
import guideme.libs.mdast.model.MdAstNode;
import guideme.libs.mdast.model.MdAstParagraph;
import guideme.libs.mdast.model.MdAstPhrasingContent;
import guideme.libs.mdast.model.MdAstText;
import guideme.style.BorderStyle;
import guideme.style.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class Ui {
    static final ColorValue BORDER = SymbolicColor.TABLE_BORDER;
    static final ColorValue ACCENT = SymbolicColor.LINK;
    static final ColorValue HOVER = SymbolicColor.NAVBAR_ROW_HOVER;
    static final ColorValue CURRENT = SymbolicColor.NAVBAR_ROW_CURRENT;
    private static final Set<String> INLINE_BLOCK_TAGS =
            Set.of("Audio", "Badge", "BlockImage", "Button", "Icon", "ItemImage", "Spoiler");

    private Ui() {}

    static ColorValue or(ColorValue value, ColorValue fallback) {
        return value != null ? value : fallback;
    }

    static LytParagraph text(String text, TextStyle style) {
        LytParagraph paragraph = new LytParagraph();
        paragraph.setMarginTop(0);
        paragraph.setMarginBottom(0);
        paragraph.appendText(text);
        if (style != null) {
            paragraph.setStyle(style);
        }
        return paragraph;
    }

    static LytParagraph text(String text) {
        return text(text, null);
    }

    static GmBox button(String label, TextStyle style, int paddingY, int paddingX) {
        GmBox box = new GmBox();
        box.setFullWidth(false);
        box.setPaddingTop(paddingY);
        box.setPaddingBottom(paddingY);
        box.setPaddingLeft(paddingX);
        box.setPaddingRight(paddingX);
        box.append(text(label, style));
        return box;
    }

    static void reloadOnClick(GmBox box, ResourceLocation pageId, int key, int value) {
        box.setOnClick(Links.withSound(host -> {
            PageState.set(pageId, key, value);
            host.reloadPage();
        }));
    }

    static ItemStack item(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        String value = Attrs.string(compiler, el, name);
        if (value == null || value.isBlank()) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(value.trim());
        Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (item == null) {
            sink.appendError(compiler, name + " is not an item id: \"" + value + "\"", el);
            return null;
        }
        return new ItemStack(item);
    }

    static void compileContent(PageCompiler compiler, MdxJsxElementFields el, GmBox target) {
        if (el instanceof MdxJsxTextElement) {
            LytParagraph paragraph = text("");
            compiler.compileFlowContext(el.children(), paragraph);
            target.append(paragraph);
        } else {
            compiler.compileBlockContext(blocks(compiler, el.children()), target);
        }
        BoxAttrs.finishChildren(target);
    }

    static String translate(String key, Object... args) {
        return I18n.get(key, args);
    }

    static List<Component> wrap(String text, int width) {
        return Minecraft.getInstance().font.getSplitter().splitLines(text, width, Style.EMPTY).stream()
                .map(line -> (Component) Component.literal(line.getString()))
                .toList();
    }

    static BorderStyle line(ColorValue color, int width) {
        return new BorderStyle(color, width);
    }

    static List<MdxJsxElementFields> childTags(MdxJsxElementFields el, String name) {
        List<MdxJsxElementFields> result = new ArrayList<>();
        for (MdAstAnyContent child : splitTags(el.children())) {
            if (child instanceof MdxJsxFlowElement flow && name.equals(flow.name())) {
                result.add(flow);
            } else if (child instanceof MdxJsxTextElement text && name.equals(text.name())) {
                result.add(text);
            }
        }
        return result;
    }

    static List<MdAstAnyContent> without(MdxJsxElementFields el, String name) {
        List<MdAstAnyContent> result = new ArrayList<>();
        for (MdAstAnyContent child : lift(el.children(), name::equals)) {
            boolean match = (child instanceof MdxJsxFlowElement flow && name.equals(flow.name()))
                    || (child instanceof MdxJsxTextElement text && name.equals(text.name()));
            if (!match) {
                result.add(child);
            }
        }
        return result;
    }

    static void compileShown(PageCompiler compiler, List<MdxJsxElementFields> parts, int shown, GmBox box) {
        for (int i = 0; i < parts.size(); i++) {
            if (i == shown || PageLocks.areIgnored(compiler)) {
                compiler.compileBlockContext(blocks(compiler, parts.get(i).children()), box);
            }
        }
    }

    static List<MdAstAnyContent> blocks(PageCompiler compiler, List<? extends MdAstAnyContent> children) {
        Map<String, TagCompiler> tags = new HashMap<>();
        for (TagCompiler tag : compiler.getExtensions(TagCompiler.EXTENSION_POINT)) {
            for (String name : tag.getTagNames()) {
                tags.put(name, tag);
            }
        }
        return lift(children, name -> {
            TagCompiler tag = tags.get(name);
            return tag == null
                    || !(INLINE_BLOCK_TAGS.contains(name)
                            || tag instanceof FlowTagCompiler
                            || tag instanceof TooltipTag);
        });
    }

    static List<MdAstAnyContent> splitTags(List<? extends MdAstAnyContent> children) {
        return lift(children, tag -> true);
    }

    private static List<MdAstAnyContent> lift(
            List<? extends MdAstAnyContent> children, Predicate<String> liftsParagraph) {
        List<MdAstAnyContent> result = new ArrayList<>();
        for (MdAstAnyContent child : children) {
            if (child instanceof MdAstParagraph paragraph
                    && onlyTags(paragraph)
                    && paragraph.children().stream()
                            .anyMatch(content ->
                                    content instanceof MdxJsxTextElement text && liftsParagraph.test(text.name()))) {
                for (MdAstPhrasingContent content : paragraph.children()) {
                    if (content instanceof MdxJsxTextElement text) {
                        result.add(toFlow(text));
                    }
                }
            } else {
                result.add(child);
            }
        }
        return result;
    }

    private static boolean onlyTags(MdAstParagraph paragraph) {
        boolean anyTag = false;
        for (MdAstPhrasingContent content : paragraph.children()) {
            if (content instanceof MdxJsxTextElement) {
                anyTag = true;
            } else if (!isBlank(content) && !(content instanceof MdAstBreak)) {
                return false;
            }
        }
        return anyTag;
    }

    private static MdxJsxFlowElement toFlow(MdxJsxTextElement text) {
        MdxJsxFlowElement flow = new MdxJsxFlowElement(text.name(), text.attributes());
        flow.position = text.position;
        if (text.children().stream().anyMatch(child -> !isBlank(child))) {
            MdAstParagraph paragraph = new MdAstParagraph();
            paragraph.position = text.position;
            for (MdAstPhrasingContent child : text.children()) {
                paragraph.addChild((MdAstNode) child);
            }
            flow.addChild(paragraph);
        }
        return flow;
    }

    static boolean isBlank(MdAstAnyContent node) {
        return node instanceof MdAstText text && text.value.isBlank();
    }

    static void requireOnly(PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String name) {
        for (MdAstAnyContent child : splitTags(el.children())) {
            boolean match = (child instanceof MdxJsxFlowElement flow && name.equals(flow.name()))
                    || (child instanceof MdxJsxTextElement text && name.equals(text.name()));
            if (!match && !isBlank(child)) {
                sink.appendError(compiler, el.name() + " can only hold " + name + " tags", el);
                return;
            }
        }
    }
}
