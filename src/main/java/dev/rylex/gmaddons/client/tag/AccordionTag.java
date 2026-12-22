package dev.rylex.gmaddons.client.tag;

import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytVBox;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

public final class AccordionTag extends BlockTagCompiler {
    private static final String ITEM = "Details";

    @Override
    public Set<String> getTagNames() {
        return Set.of("Accordion");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        Ui.requireOnly(compiler, parent, el, ITEM);
        List<MdxJsxElementFields> items = Ui.childTags(el, ITEM);
        if (items.isEmpty()) {
            parent.appendError(compiler, "Accordion needs at least one Details", el);
            return;
        }
        int start = -1;
        for (int i = 0; i < items.size(); i++) {
            if (Boolean.TRUE.equals(Attrs.flag(compiler, parent, items.get(i), "open"))) {
                start = i;
                break;
            }
        }
        int key = PageState.key(el, "Accordion");
        int openIndex = PageState.get(compiler, key, start);
        ResourceLocation pageId = compiler.getPageId();

        LytVBox group = new LytVBox();
        group.setMarginTop(5);
        group.setMarginBottom(5);
        group.setGap(2);
        for (int i = 0; i < items.size(); i++) {
            MdxJsxElementFields item = items.get(i);
            String summary = Attrs.string(compiler, item, "summary");
            if (summary == null) {
                parent.appendError(compiler, "Missing summary attribute", item);
                continue;
            }
            boolean open = PageLocks.areIgnored(compiler) || i == openIndex;
            int target = open ? -1 : i;
            DetailsBlock details = new DetailsBlock(summary, open, Links.withSound(host -> {
                PageState.set(pageId, key, target);
                host.reloadPage();
            }));
            if (open) {
                compiler.compileBlockContext(Ui.blocks(compiler, item.children()), details.body());
            }
            group.append(details);
        }
        parent.append(group);
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        for (MdxJsxElementFields item : Ui.childTags(el, ITEM)) {
            String summary = Attrs.string(item, "summary");
            if (summary != null) {
                sink.appendText(item, summary);
            }
            indexer.indexContent(item.children(), sink);
        }
    }
}
