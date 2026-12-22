package dev.rylex.gmaddons.client.tag;

import guideme.Guide;
import guideme.Guides;
import guideme.compiler.FrontmatterNavigation;
import guideme.compiler.PageCompiler;
import guideme.compiler.ParsedGuidePage;
import guideme.document.block.LytBlock;
import guideme.document.block.LytDocument;
import guideme.document.block.LytHeading;
import guideme.internal.search.GuideSearch;
import guideme.navigation.NavigationTree;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;

public final class PageLocks {
    private static final String KEY = "locked";
    private static final long RECHECK_NANOS = 250_000_000L;
    private static final int MAX_DEPTH = 64;
    private static final Map<ParsedGuidePage, Lock> LOCKS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Guide, Locks> GUIDES = Collections.synchronizedMap(new WeakHashMap<>());
    private static boolean ignored;

    private PageLocks() {}

    record Lock(Gate gate, String hint, String error) {
        static final Lock NONE = new Lock(Gate.NONE, null, null);

        boolean active() {
            return error == null && !gate.isEmpty();
        }

        boolean open() {
            return LockedTag.isUnlocked(gate);
        }
    }

    static Lock parse(Object value) {
        if (value == null) {
            return Lock.NONE;
        }
        if (!(value instanceof Map<?, ?> map)) {
            return error("locked has to hold advancement, stage or hint keys");
        }
        Object advancement = map.get("advancement");
        if (advancement instanceof List<?> list && list.stream().allMatch(String.class::isInstance)) {
            advancement = list.stream().map(String.class::cast).collect(Collectors.joining(","));
        }
        Object require = map.get("require");
        Object stage = map.get("stage");
        Object hint = map.get("hint");
        for (Object part : new Object[] {advancement, require, stage, hint}) {
            if (part != null && !(part instanceof String)) {
                return error("locked advancement, require, stage and hint have to be text");
            }
        }
        Gate.Require mode;
        switch (require == null ? "all" : ((String) require).trim().toLowerCase(Locale.ROOT)) {
            case "all" -> mode = Gate.Require.ALL;
            case "any" -> mode = Gate.Require.ANY;
            default -> {
                return error("locked require must be all or any, not \"" + require + "\"");
            }
        }
        List<ResourceLocation> ids;
        try {
            ids = Gate.ids((String) advancement);
        } catch (IllegalArgumentException e) {
            return error("locked " + e.getMessage());
        }
        String stageText = stage == null ? "" : ((String) stage).trim();
        Gate gate = new Gate(ids, mode, stageText.isEmpty() ? null : stageText);
        if (gate.isEmpty()) {
            return error("locked needs an advancement or a stage");
        }
        return new Lock(gate, (String) hint, null);
    }

    private static Lock error(String message) {
        return new Lock(Gate.NONE, null, message);
    }

    static Lock lock(ParsedGuidePage page) {
        return LOCKS.computeIfAbsent(
                page, key -> parse(key.getFrontmatter().additionalProperties().get(KEY)));
    }

    static boolean areIgnored(PageCompiler compiler) {
        return ignored || !(compiler.getPageCollection() instanceof Guide);
    }

    public static void ignoring(Runnable action) {
        boolean before = ignored;
        ignored = true;
        try {
            action.run();
        } finally {
            ignored = before;
        }
    }

    public static void apply(PageCompiler compiler, LytDocument document) {
        if (!(compiler.getPageCollection() instanceof Guide guide)) {
            return;
        }
        ParsedGuidePage page = guide.getParsedPage(compiler.getPageId());
        if (page == null) {
            return;
        }
        Lock lock = lock(page);
        if (lock.error() != null) {
            List<LytBlock> blocks = new ArrayList<>(document.getBlocks());
            document.clearContent();
            document.appendError(compiler, lock.error(), page.getAstRoot());
            blocks.forEach(document::append);
            return;
        }
        if (ignored || !lock.active() || lock.open()) {
            return;
        }
        LockWatch.watch(page.getId(), lock.gate());
        document.clearContent();
        LytHeading title = new LytHeading();
        title.setDepth(1);
        title.appendText(Ui.translate("gmaddons.locked.title"));
        document.append(title);
        document.append(LockedTag.lockedBox(lock.gate(), lock.hint()));
    }

    public static NavigationTree navigation(Guide guide, NavigationTree source) {
        if (source == null || ignored) {
            return source;
        }
        Locks locks = GUIDES.get(guide);
        if (locks == null || locks.source != source) {
            locks = Locks.of(guide, source);
            GUIDES.put(guide, locks);
        }
        return locks.tree();
    }

    public static List<GuideSearch.SearchResult> visible(List<GuideSearch.SearchResult> results) {
        if (results == null || results.isEmpty() || ignored) {
            return results;
        }
        List<GuideSearch.SearchResult> shown = new ArrayList<>(results.size());
        for (GuideSearch.SearchResult result : results) {
            if (!hidden(result.guideId(), result.pageId())) {
                shown.add(result);
            }
        }
        return shown.size() == results.size() ? results : shown;
    }

    private static boolean hidden(ResourceLocation guideId, ResourceLocation pageId) {
        Guide guide = Guides.getById(guideId);
        if (guide == null) {
            return false;
        }
        guide.getNavigationTree();
        Locks locks = GUIDES.get(guide);
        return locks != null && locks.hidden().contains(pageId);
    }

    private static final class Locks {
        private final NavigationTree source;
        private final Collection<ParsedGuidePage> pages;
        private final Map<ResourceLocation, Lock> locks;
        private final Map<ResourceLocation, Set<ResourceLocation>> below;
        private Set<ResourceLocation> hidden = Set.of();
        private NavigationTree filtered;
        private long checkedAt;
        private boolean checked;

        private Locks(
                NavigationTree source,
                Collection<ParsedGuidePage> pages,
                Map<ResourceLocation, Lock> locks,
                Map<ResourceLocation, Set<ResourceLocation>> below) {
            this.source = source;
            this.pages = pages;
            this.locks = locks;
            this.below = below;
        }

        static Locks of(Guide guide, NavigationTree source) {
            Collection<ParsedGuidePage> pages;
            try {
                pages = List.copyOf(guide.getPages());
            } catch (IllegalStateException e) {
                return new Locks(source, List.of(), Map.of(), Map.of());
            }
            Map<ResourceLocation, Lock> locks = new HashMap<>();
            Map<ResourceLocation, ResourceLocation> parents = new HashMap<>();
            for (ParsedGuidePage page : pages) {
                Lock lock = lock(page);
                if (lock.active()) {
                    locks.put(page.getId(), lock);
                }
                FrontmatterNavigation navigation = page.getFrontmatter().navigationEntry();
                if (navigation != null && navigation.parent() != null) {
                    parents.put(page.getId(), navigation.parent());
                }
            }
            Map<ResourceLocation, Set<ResourceLocation>> below = new HashMap<>();
            for (ResourceLocation locked : locks.keySet()) {
                below.put(locked, new HashSet<>(Set.of(locked)));
            }
            if (!locks.isEmpty()) {
                for (ParsedGuidePage page : pages) {
                    ResourceLocation parent = parents.get(page.getId());
                    for (int depth = 0; parent != null && depth < MAX_DEPTH; depth++) {
                        Set<ResourceLocation> under = below.get(parent);
                        if (under != null) {
                            under.add(page.getId());
                        }
                        parent = parents.get(parent);
                    }
                }
            }
            return new Locks(source, pages, locks, below);
        }

        Set<ResourceLocation> hidden() {
            if (locks.isEmpty()) {
                return Set.of();
            }
            long now = System.nanoTime();
            if (checked && now - checkedAt < RECHECK_NANOS) {
                return hidden;
            }
            checked = true;
            checkedAt = now;
            Set<ResourceLocation> fresh = new HashSet<>();
            for (Map.Entry<ResourceLocation, Lock> entry : locks.entrySet()) {
                if (!entry.getValue().open()) {
                    fresh.addAll(below.get(entry.getKey()));
                }
            }
            if (!fresh.equals(hidden)) {
                hidden = Set.copyOf(fresh);
                filtered = null;
            }
            return hidden;
        }

        NavigationTree tree() {
            Set<ResourceLocation> current = hidden();
            if (current.isEmpty()) {
                return source;
            }
            if (filtered == null) {
                filtered = NavigationTree.build(pages.stream()
                        .filter(page -> !current.contains(page.getId()))
                        .toList());
            }
            return filtered;
        }
    }
}
