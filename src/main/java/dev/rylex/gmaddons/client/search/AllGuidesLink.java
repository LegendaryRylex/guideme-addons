package dev.rylex.gmaddons.client.search;

import dev.rylex.gmaddons.Gmaddons;
import guideme.Guides;
import guideme.internal.screen.GuideSearchScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = Gmaddons.MOD_ID, value = Dist.CLIENT)
public final class AllGuidesLink {
    private AllGuidesLink() {}

    @SubscribeEvent
    static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof GuideSearchScreen screen)
                || Guides.getAll().size() < 2) {
            return;
        }
        EditBox field = screen.children().stream()
                .filter(EditBox.class::isInstance)
                .map(EditBox.class::cast)
                .findFirst()
                .orElse(null);
        if (field == null) {
            return;
        }
        TextLink link = new TextLink(
                0, field.getY(), Component.translatable("gmaddons.search.all_guides"), () -> Minecraft.getInstance()
                        .setScreen(new AllGuidesSearchScreen(field.getValue(), screen.getGuide(), screen)));
        field.setWidth(field.getWidth() - link.getWidth() - 8);
        field.setCursorPosition(field.getCursorPosition());
        link.setX(field.getX() + field.getWidth() + 4);
        event.addListener(link);
    }
}
