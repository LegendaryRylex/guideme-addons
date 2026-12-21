package dev.rylex.gmaddons.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.rylex.gmaddons.client.tag.PageLocks;
import guideme.internal.MutableGuide;
import guideme.navigation.NavigationTree;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MutableGuide.class)
abstract class MutableGuideMixin {

    @ModifyReturnValue(method = "getNavigationTree", at = @At("RETURN"))
    private NavigationTree gmaddons$hideLockedPages(NavigationTree tree) {
        return PageLocks.navigation((MutableGuide) (Object) this, tree);
    }
}
