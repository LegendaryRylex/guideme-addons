package dev.rylex.gmaddons.client.tag;

import guideme.document.LytRect;
import guideme.ui.GuideUiHost;
import guideme.ui.UiPoint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

final class HoverPoint {
    private HoverPoint() {}

    static boolean isOver(LytRect bounds) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.screen instanceof GuideUiHost host) || bounds == null) {
            return false;
        }
        MouseHandler mouse = minecraft.mouseHandler;
        double x = mouse.xpos() * minecraft.screen.width / minecraft.getWindow().getScreenWidth();
        double y =
                mouse.ypos() * minecraft.screen.height / minecraft.getWindow().getScreenHeight();
        UiPoint point = host.getDocumentPoint(x, y);
        return point != null && bounds.contains(point.x(), point.y());
    }
}
