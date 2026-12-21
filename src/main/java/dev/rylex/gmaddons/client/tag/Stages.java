package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.compat.ftbteams.FtbTeamStages;
import dev.rylex.gmaddons.compat.kubejs.KubeJsStages;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

final class Stages {
    private static final boolean KUBEJS = ModList.get().isLoaded("kubejs");
    private static final boolean FTB_TEAMS = ModList.get().isLoaded("ftbteams");
    private static boolean teamStagesBroken;
    private static boolean kubeJsBroken;

    private Stages() {}

    static boolean has(Player player, String stage) {
        if (player == null) {
            return false;
        }
        if (KUBEJS && !kubeJsBroken) {
            try {
                if (KubeJsStages.has(player, stage)) {
                    return true;
                }
            } catch (LinkageError | ClassCastException e) {
                kubeJsBroken = true;
            }
        }
        if (FTB_TEAMS && !teamStagesBroken) {
            try {
                return FtbTeamStages.has(stage);
            } catch (LinkageError e) {
                teamStagesBroken = true;
            }
        }
        return false;
    }
}
