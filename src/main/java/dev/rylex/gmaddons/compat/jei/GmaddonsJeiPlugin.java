package dev.rylex.gmaddons.compat.jei;

import dev.rylex.gmaddons.Gmaddons;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public final class GmaddonsJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return Gmaddons.id("guide_search");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        JeiGuideSearch.setRuntime(runtime);
    }

    @Override
    public void onRuntimeUnavailable() {
        JeiGuideSearch.setRuntime(null);
    }
}
