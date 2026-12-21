package dev.rylex.gmaddons.client.tag;

import guideme.color.ColorValue;
import guideme.compiler.IndexingContext;
import guideme.compiler.IndexingSink;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.TextStyle;
import guideme.ui.GuideUiHost;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class CarouselTag extends BlockTagCompiler {
    private static final String SLIDE = "Slide";
    private static final String PREVIOUS = "\u25C0";
    private static final String NEXT = "\u25B6";
    private static final String DOT = "\u25CF";
    private static final String EMPTY_DOT = "\u25CB";

    @Override
    public Set<String> getTagNames() {
        return Set.of("Carousel");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        Ui.requireOnly(compiler, parent, el, SLIDE);
        List<MdxJsxElementFields> slides = Ui.childTags(el, SLIDE);
        if (slides.isEmpty()) {
            parent.appendError(compiler, "Carousel needs at least one Slide", el);
            return;
        }
        int key = PageState.key(el, "Carousel");
        int count = slides.size();
        int current = Math.floorMod(PageState.get(compiler, key, 0), count);
        int interval = Attrs.integer(compiler, parent, el, "interval", 0, 0);
        ColorValue accent = Ui.or(Attrs.color(compiler, parent, el, "accent"), Ui.ACCENT);
        ResourceLocation pageId = compiler.getPageId();

        Timer timer = PageState.keep(compiler, key, Timer.class, Timer::new);
        Carousel root = new Carousel(pageId, key, (current + 1) % count, interval, timer);
        timer.owner = new WeakReference<>(root);
        root.setFullWidth(true);
        root.setMarginTop(5);
        root.setMarginBottom(5);
        root.setGap(4);
        BoxAttrs.apply(compiler, parent, el, root, true);

        GmBox slide = new GmBox();
        slide.setFullWidth(true);
        compiler.compileBlockContext(Ui.blocks(compiler, slides.get(current).children()), slide);
        BoxAttrs.finishChildren(slide);
        root.append(slide);

        if (count > 1) {
            GmBox controls = new GmBox();
            controls.setDirection(GmBox.Direction.ROW);
            controls.setJustify(GmBox.Justify.CENTER);
            controls.setAlign(GmBox.Align.CENTER);
            controls.setGap(4);
            controls.setFullWidth(true);
            controls.append(control(PREVIOUS, null, pageId, key, timer, Math.floorMod(current - 1, count)));
            for (int i = 0; i < count; i++) {
                boolean active = i == current;
                GmBox dot = control(
                        active ? DOT : EMPTY_DOT,
                        active ? TextStyle.builder().color(accent).build() : null,
                        pageId,
                        key,
                        timer,
                        i);
                if (active) {
                    dot.setOnClick(null);
                    dot.setHoverBackground(null);
                }
                controls.append(dot);
            }
            controls.append(control(NEXT, null, pageId, key, timer, (current + 1) % count));
            root.append(controls);
        }
        parent.append(root);
    }

    private static GmBox control(
            String label, TextStyle style, ResourceLocation pageId, int key, Timer timer, int target) {
        GmBox button = Ui.button(label, style, 2, 5);
        button.setHoverBackground(Ui.HOVER);
        button.setOnClick(Links.withSound(host -> {
            timer.ticks = 0;
            PageState.set(pageId, key, target);
            host.reloadPage();
        }));
        return button;
    }

    @Override
    public void index(IndexingContext indexer, MdxJsxElementFields el, IndexingSink sink) {
        for (MdxJsxElementFields slide : Ui.childTags(el, SLIDE)) {
            indexer.indexContent(slide.children(), sink);
        }
    }

    private static final class Timer {
        private int ticks;
        private WeakReference<Carousel> owner = new WeakReference<>(null);
    }

    private static final class Carousel extends GmBox {
        private static final int TICKS_PER_SECOND = 20;
        private final ResourceLocation pageId;
        private final int key;
        private final int next;
        private final int intervalTicks;
        private final Timer timer;

        private Carousel(ResourceLocation pageId, int key, int next, int intervalSeconds, Timer timer) {
            this.pageId = pageId;
            this.key = key;
            this.next = next;
            this.intervalTicks = intervalSeconds * TICKS_PER_SECOND;
            this.timer = timer;
        }

        @Override
        public void tick() {
            if (intervalTicks <= 0 || timer.owner.get() != this || isHovered()) {
                return;
            }
            if (++timer.ticks >= intervalTicks && Minecraft.getInstance().screen instanceof GuideUiHost host) {
                timer.ticks = 0;
                PageState.set(pageId, key, next);
                host.reloadPage();
            }
        }
    }
}
