package dev.rylex.gmaddons.mixin;

import dev.rylex.gmaddons.client.nav.NavWidget;
import dev.rylex.gmaddons.client.nav.NavigationHost;
import guideme.internal.screen.DocumentScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DocumentScreen.class)
abstract class DocumentScreenMixin {

    @Inject(method = "renderDocumentTooltip", at = @At("HEAD"), cancellable = true)
    private void gmaddons$hideTooltipUnderMenu(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if ((Object) this instanceof NavigationHost host) {
            NavWidget navigation = host.gmaddons$navigation();
            if (navigation != null && navigation.covers(mouseX, mouseY)) {
                ci.cancel();
            }
        }
    }
}
