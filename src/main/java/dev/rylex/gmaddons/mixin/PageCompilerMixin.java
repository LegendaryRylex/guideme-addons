package dev.rylex.gmaddons.mixin;

import dev.rylex.gmaddons.client.tag.PageLocks;
import dev.rylex.gmaddons.client.tag.PageLook;
import dev.rylex.gmaddons.client.tag.StyleTag;
import dev.rylex.gmaddons.client.theme.ThemeState;
import guideme.compiler.PageCompiler;
import guideme.document.block.LytDocument;
import guideme.libs.mdast.model.MdAstRoot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PageCompiler.class)
abstract class PageCompilerMixin {

    @Inject(
            method = "compile(Lguideme/libs/mdast/model/MdAstRoot;)Lguideme/document/block/LytDocument;",
            at = @At("HEAD"))
    private void gmaddons$pickStyle(MdAstRoot root, CallbackInfoReturnable<LytDocument> cir) {
        ThemeState.begin((PageCompiler) (Object) this, StyleTag.requested(root));
    }

    @Inject(
            method = "compile(Lguideme/libs/mdast/model/MdAstRoot;)Lguideme/document/block/LytDocument;",
            at = @At("RETURN"))
    private void gmaddons$applyPageLook(MdAstRoot root, CallbackInfoReturnable<LytDocument> cir) {
        PageLocks.apply((PageCompiler) (Object) this, cir.getReturnValue());
        PageLook.apply((PageCompiler) (Object) this, cir.getReturnValue());
    }
}
