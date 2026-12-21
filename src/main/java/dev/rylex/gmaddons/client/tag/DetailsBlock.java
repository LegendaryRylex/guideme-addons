package dev.rylex.gmaddons.client.tag;

import guideme.document.block.LytParagraph;
import guideme.document.block.LytVBox;
import guideme.document.flow.LytFlowLink;
import guideme.ui.GuideUiHost;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;

final class DetailsBlock extends LytVBox {
    private static final String CLOSED = "\u25B6 ";
    private static final String OPEN = "\u25BC ";

    private final LytVBox body = new LytVBox();

    DetailsBlock(String summary, ResourceLocation pageId, int key, boolean open) {
        this(summary, open, host -> {
            PageState.set(pageId, key, open ? 0 : 1);
            host.reloadPage();
        });
    }

    DetailsBlock(String summary, boolean open, Consumer<GuideUiHost> onToggle) {
        LytFlowLink link = new LytFlowLink();
        link.appendText((open ? OPEN : CLOSED) + summary);
        link.setClickCallback(onToggle);
        LytParagraph header = new LytParagraph();
        header.append(link);
        append(header);

        body.setPaddingLeft(10);
        body.setPaddingTop(2);
        if (open) {
            append(body);
        }
    }

    LytVBox body() {
        return body;
    }
}
