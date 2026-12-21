package dev.rylex.gmaddons.client.tag;

import guideme.PageAnchor;
import guideme.document.LytRect;
import guideme.document.block.LytDocument;
import guideme.document.block.LytHeading;
import guideme.document.block.LytNode;
import guideme.document.block.LytParagraph;
import guideme.document.block.LytVBox;
import guideme.document.block.LytVisitor;
import guideme.document.flow.LytFlowLink;
import guideme.layout.LayoutContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

final class ContentsBlock extends LytVBox {
    private static final int INDENT = 8;

    private final ResourceLocation pageId;
    private final int maxDepth;
    private final String title;
    private boolean built;

    ContentsBlock(ResourceLocation pageId, int maxDepth, String title) {
        this.pageId = pageId;
        this.maxDepth = maxDepth;
        this.title = title;
    }

    @Override
    protected LytRect computeBoxLayout(LayoutContext context, int x, int y, int availableWidth) {
        if (!built) {
            built = true;
            build();
        }
        return super.computeBoxLayout(context, x, y, availableWidth);
    }

    private void build() {
        LytDocument document = getDocument();
        if (document == null) {
            return;
        }
        if (title != null) {
            LytParagraph heading = LytParagraph.of(title);
            heading.modifyStyle(style -> style.bold(true));
            heading.setMarginBottom(2);
            append(heading);
        }
        List<LytHeading> headings = new ArrayList<>();
        document.visit(new LytVisitor() {
            @Override
            public Result beforeNode(LytNode node) {
                if (node instanceof LytHeading heading && heading.getDepth() >= 2 && heading.getDepth() <= maxDepth) {
                    headings.add(heading);
                }
                return Result.CONTINUE;
            }
        });
        for (LytHeading heading : headings) {
            String text = heading.getTextContent();
            LytFlowLink link = new LytFlowLink();
            link.setPageLink(new PageAnchor(pageId, ValueParser.slug(text)));
            link.appendText(text);
            LytParagraph line = new LytParagraph();
            line.append(link);
            line.setMarginLeft((heading.getDepth() - 2) * INDENT);
            line.setMarginBottom(1);
            append(line);
        }
    }
}
