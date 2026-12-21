package dev.rylex.gmaddons.compat.ftbteams;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.api.TeamStagesHelper;
import dev.ftb.mods.ftbteams.api.client.ClientTeamManager;

public final class FtbTeamStages {
    private FtbTeamStages() {}

    public static boolean has(String stage) {
        if (!FTBTeamsAPI.api().isClientManagerLoaded()) {
            return false;
        }
        ClientTeamManager manager = FTBTeamsAPI.api().getClientManager();
        Team team = manager.selfTeam();
        return team != null && TeamStagesHelper.hasTeamStage(team, stage);
    }
}
