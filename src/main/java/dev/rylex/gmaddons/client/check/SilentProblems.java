package dev.rylex.gmaddons.client.check;

import com.mojang.serialization.JavaOps;
import dev.rylex.gmaddons.client.check.PageProblems.Problem;
import guideme.Guide;
import guideme.compiler.AnchorIndexer;
import guideme.compiler.Frontmatter;
import guideme.compiler.FrontmatterNavigation;
import guideme.compiler.IdUtils;
import guideme.compiler.PageCompiler;
import guideme.compiler.ParsedGuidePage;
import guideme.document.block.LytVBox;
import guideme.indices.CategoryIndex;
import guideme.libs.mdast.MdAstYamlFrontmatter;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.mdx.model.MdxJsxFlowElement;
import guideme.libs.mdast.model.MdAstLink;
import guideme.libs.mdast.model.MdAstParent;
import guideme.libs.unist.UnistNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;

final class SilentProblems {
    private static final Set<String> LINK_TAGS = Set.of("a", "Button", "Card");

    private final Map<String, Boolean> anchors = new HashMap<>();

    static List<UnistNode> nodes(ParsedGuidePage page) {
        List<UnistNode> out = new ArrayList<>();
        collect(page.getAstRoot(), out);
        return out;
    }

    private static void collect(UnistNode node, List<UnistNode> out) {
        out.add(node);
        if (node instanceof MdAstParent<?> parent) {
            for (Object child : parent.children()) {
                if (child instanceof UnistNode next) {
                    collect(next, out);
                }
            }
        }
    }

    static Problem noStartPage(Guide guide) {
        return new Problem(
                "The guide's start page " + guide.getStartPage()
                        + " does not exist, so the guide opens on a page-not-found message",
                "",
                0);
    }

    Set<Problem> find(Guide guide, ParsedGuidePage page, List<UnistNode> nodes) {
        Set<Problem> out = new LinkedHashSet<>();
        frontmatter(page, nodes, out);
        navigation(guide, page, nodes, out);
        itemIds(page, nodes, out);
        categories(page, nodes, out);
        for (UnistNode node : nodes) {
            anchor(guide, page, node, out);
            emptyTag(guide, page, node, out);
        }
        return out;
    }

    private static void frontmatter(ParsedGuidePage page, List<UnistNode> nodes, Set<Problem> out) {
        Frontmatter read = page.getFrontmatter();
        if (read.navigationEntry() != null || !read.additionalProperties().isEmpty()) {
            return;
        }
        for (UnistNode node : nodes) {
            if (!(node instanceof MdAstYamlFrontmatter yaml) || yaml.value == null || yaml.value.isBlank()) {
                continue;
            }
            try {
                Frontmatter.parse(page.getId(), yaml.value);
            } catch (RuntimeException e) {
                String why = e.getMessage() == null ? e.toString() : e.getMessage();
                out.add(new Problem(
                        "The frontmatter can't be read, so the page has no sidebar entry, items or categories",
                        why,
                        PageProblems.line(node)));
            }
            return;
        }
    }

    private static void navigation(Guide guide, ParsedGuidePage page, List<UnistNode> nodes, Set<Problem> out) {
        FrontmatterNavigation navigation = page.getFrontmatter().navigationEntry();
        if (navigation == null) {
            return;
        }
        if (navigation.parent() != null) {
            parent(guide, page, navigation, keyLine(nodes, "parent"), out);
        }
        var icon = navigation.iconItemId();
        if (icon == null) {
            return;
        }
        if (!BuiltInRegistries.ITEM.containsKey(icon)) {
            out.add(new Problem(
                    "The sidebar icon " + icon + " is not an item in this game", "", keyLine(nodes, "icon")));
            return;
        }
        var level = Minecraft.getInstance().level;
        if (navigation.iconComponents() != null && level != null) {
            var ops = level.registryAccess().createSerializationContext(JavaOps.INSTANCE);
            DataComponentPatch.CODEC
                    .parse(ops, navigation.iconComponents())
                    .error()
                    .ifPresent(error -> out.add(new Problem(
                            "The icon_components can't be read", error.message(), keyLine(nodes, "icon_components"))));
        }
    }

    private static void parent(
            Guide guide, ParsedGuidePage page, FrontmatterNavigation navigation, int line, Set<Problem> out) {
        var parent = navigation.parent();
        ParsedGuidePage parentPage = guide.getParsedPage(parent);
        if (parentPage == null) {
            out.add(new Problem(
                    "The parent page " + parent + " does not exist, so this page is missing from the sidebar",
                    "",
                    line));
            return;
        }
        if (parentPage.getFrontmatter().navigationEntry() == null) {
            out.add(new Problem(
                    "The parent page " + parent + " has no sidebar entry, so this page is missing from the sidebar",
                    "",
                    line));
            return;
        }
        Set<Object> seen = new HashSet<>();
        var next = parent;
        while (next != null && !next.equals(page.getId()) && seen.add(next)) {
            ParsedGuidePage above = guide.getParsedPage(next);
            FrontmatterNavigation entry =
                    above == null ? null : above.getFrontmatter().navigationEntry();
            next = entry == null ? null : entry.parent();
        }
        if (next != null && next.equals(page.getId())) {
            out.add(new Problem(
                    "The parent page " + parent + " leads back to this page, so it is missing from the sidebar",
                    "",
                    line));
        }
    }

    private static void itemIds(ParsedGuidePage page, List<UnistNode> nodes, Set<Problem> out) {
        Object value = page.getFrontmatter().additionalProperties().get("item_ids");
        if (value == null) {
            return;
        }
        int keyLine = keyLine(nodes, "item_ids");
        if (!(value instanceof List<?> items)) {
            out.add(new Problem("item_ids is not a list, so GuideMe ignores it", "", keyLine));
            return;
        }
        for (Object item : items) {
            if (!(item instanceof String text)) {
                out.add(new Problem("item_ids has an entry that is not text: " + item, "", keyLine));
                continue;
            }
            int line = valueLine(nodes, text);
            try {
                var id = IdUtils.resolveId(text, page.getId().getNamespace());
                if (!BuiltInRegistries.ITEM.containsKey(id)) {
                    out.add(new Problem("item_ids lists " + id + ", which is not an item in this game", "", line));
                }
            } catch (RuntimeException e) {
                out.add(new Problem("item_ids has an id that is not valid: " + text, "", line));
            }
        }
    }

    private static void categories(ParsedGuidePage page, List<UnistNode> nodes, Set<Problem> out) {
        Object value = page.getFrontmatter().additionalProperties().get("categories");
        if (value == null) {
            return;
        }
        int line = keyLine(nodes, "categories");
        if (!(value instanceof List<?> entries)) {
            out.add(new Problem("categories is not a list, so GuideMe ignores it", "", line));
            return;
        }
        for (Object entry : entries) {
            if (!(entry instanceof String)) {
                out.add(new Problem("categories has an entry that is not text: " + entry, "", line));
            }
        }
    }

    private void anchor(Guide guide, ParsedGuidePage page, UnistNode node, Set<Problem> out) {
        String href = "";
        if (node instanceof MdAstLink link && link.url != null) {
            href = link.url.trim();
        } else if (node instanceof MdxJsxElementFields tag && tag.name() != null && LINK_TAGS.contains(tag.name())) {
            href = tag.getAttributeString("href", "").trim();
        }
        int hash = href.indexOf('#');
        if (hash < 0 || hash == href.length() - 1 || href.contains("://")) {
            return;
        }
        String anchor = href.substring(hash + 1);
        try {
            var target = IdUtils.resolveLink(href.substring(0, hash), page.getId());
            ParsedGuidePage targetPage = guide.getParsedPage(target);
            if (targetPage == null) {
                return;
            }
            String key = guide.getId() + " " + target + "#" + anchor;
            Boolean found = anchors.get(key);
            if (found == null) {
                found = new AnchorIndexer(guide.getPage(target).document()).get(anchor) != null;
                anchors.put(key, found);
            }
            if (!found) {
                out.add(new Problem(
                        "The link goes to #" + anchor + ", but " + target
                                + " has no heading or anchor by that name, so it opens at the top",
                        "",
                        PageProblems.line(node)));
            }
        } catch (RuntimeException | LinkageError e) {
            return;
        }
    }

    private static void emptyTag(Guide guide, ParsedGuidePage page, UnistNode node, Set<Problem> out) {
        if (!(node instanceof MdxJsxElementFields tag) || tag.name() == null) {
            return;
        }
        try {
            if (tag.name().equals("CategoryIndex")) {
                String category = tag.getAttributeString("category", "");
                if (!category.isEmpty()
                        && guide.getIndex(CategoryIndex.class).get(category).isEmpty()) {
                    out.add(new Problem(
                            "No page is in the category " + category + ", so the list is empty",
                            "",
                            PageProblems.line(node)));
                }
            } else if (tag.name().equals("RecipesFor")
                    && node instanceof MdxJsxFlowElement element
                    && !tag.hasAttribute("fallbackText")) {
                LytVBox box = new LytVBox();
                new PageCompiler(guide, guide.getExtensions(), page.getSourcePack(), page.getId(), "")
                        .compileBlockContext(List.of(element), box);
                if (box.getChildren().isEmpty()) {
                    out.add(new Problem(
                            "No recipe GuideMe can show makes " + tag.getAttributeString("id", "")
                                    + ", so the tag shows nothing",
                            "",
                            PageProblems.line(node)));
                }
            }
        } catch (RuntimeException | LinkageError e) {
            return;
        }
    }

    private static int keyLine(List<UnistNode> nodes, String key) {
        return frontmatterLine(nodes, Pattern.compile("^\\s*" + Pattern.quote(key) + "\\s*:"));
    }

    private static int valueLine(List<UnistNode> nodes, String value) {
        return frontmatterLine(nodes, Pattern.compile("(?<![\\w:/.-])" + Pattern.quote(value) + "(?![\\w:/.-])"));
    }

    private static int frontmatterLine(List<UnistNode> nodes, Pattern wanted) {
        for (UnistNode node : nodes) {
            if (!(node instanceof MdAstYamlFrontmatter yaml) || yaml.value == null) {
                continue;
            }
            int first = Math.max(1, PageProblems.line(node));
            String[] lines = yaml.value.split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                Matcher found = wanted.matcher(lines[i]);
                if (found.find()) {
                    return first + 1 + i;
                }
            }
            return first;
        }
        return 0;
    }
}
