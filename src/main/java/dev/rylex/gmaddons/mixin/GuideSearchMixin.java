package dev.rylex.gmaddons.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.rylex.gmaddons.client.tag.PageLocks;
import guideme.internal.search.GuideSearch;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuideSearch.class)
abstract class GuideSearchMixin {

    @ModifyReturnValue(method = "searchGuide", at = @At("RETURN"))
    private List<GuideSearch.SearchResult> gmaddons$hideLockedPages(List<GuideSearch.SearchResult> results) {
        return PageLocks.visible(results);
    }
}
