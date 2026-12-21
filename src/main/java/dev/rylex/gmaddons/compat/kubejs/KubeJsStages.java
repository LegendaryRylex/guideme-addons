package dev.rylex.gmaddons.compat.kubejs;

import dev.latvian.mods.kubejs.core.PlayerKJS;
import net.minecraft.world.entity.player.Player;

public final class KubeJsStages {
    private KubeJsStages() {}

    public static boolean has(Player player, String stage) {
        return ((PlayerKJS) player).kjs$getStages().has(stage);
    }
}
