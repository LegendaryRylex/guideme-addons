package dev.rylex.gmaddons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.rylex.gmaddons.client.GmTags;
import guideme.GuideBuilder;
import guideme.extensions.ExtensionCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuideBuilder.class)
abstract class GuideBuilderMixin {

    @ModifyExpressionValue(
            method = "buildExtensions",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lguideme/extensions/ExtensionCollection;builder()Lguideme/extensions/ExtensionCollection$Builder;"))
    private ExtensionCollection.Builder gmaddons$addTags(ExtensionCollection.Builder builder) {
        return GmTags.addTo(builder);
    }
}
