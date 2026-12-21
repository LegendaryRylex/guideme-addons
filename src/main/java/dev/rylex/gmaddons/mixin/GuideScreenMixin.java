package dev.rylex.gmaddons.mixin;

import dev.rylex.gmaddons.client.nav.NavWidget;
import dev.rylex.gmaddons.client.nav.NavigationHost;
import guideme.document.LytRect;
import guideme.internal.screen.DocumentScreen;
import guideme.internal.screen.GuideNavBar;
import guideme.internal.screen.GuideScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuideScreen.class)
abstract class GuideScreenMixin extends DocumentScreen implements NavigationHost {
    @Shadow
    @Final
    private GuideNavBar navbar;

    @Unique
    private NavWidget gmaddons$navigation;

    @Unique
    private boolean gmaddons$checkedTheme;

    GuideScreenMixin(Component title) {
        super(title);
    }

    @Override
    public NavWidget gmaddons$navigation() {
        return gmaddons$navigation;
    }

    @Override
    public void gmaddons$refreshNavigation() {
        gmaddons$checkedTheme = false;
        gmaddons$navigation = null;
        rebuildWidgets();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void gmaddons$swapNavigation(CallbackInfo ci) {
        boolean created = false;
        if (!gmaddons$checkedTheme) {
            gmaddons$checkedTheme = true;
            gmaddons$navigation = NavWidget.create((GuideScreen) (Object) this);
            created = true;
        }
        if (gmaddons$navigation == null) {
            return;
        }
        removeWidget(navbar);
        addRenderableWidget(gmaddons$navigation);
        if (created) {
            gmaddons$placeNavigation();
        }
    }

    @Inject(method = "updateScreenLayout", at = @At("TAIL"))
    private void gmaddons$afterLayout(CallbackInfo ci) {
        if (gmaddons$navigation != null) {
            gmaddons$placeNavigation();
        }
    }

    @Unique
    private void gmaddons$placeNavigation() {
        if (screenRect.isEmpty()) {
            return;
        }
        LytRect document = getDocumentRect();
        setDocumentRect(gmaddons$navigation.place(screenRect, document.y(), document.height()));
        updateDocumentLayout();
    }
}
