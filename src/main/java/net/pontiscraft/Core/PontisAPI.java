package net.pontiscraft.Core;

import lombok.Getter;
import lombok.Setter;
import net.pontiscraft.Core.data.LeaderboardManager;
import net.pontiscraft.Core.database.DatabaseManager;
import net.pontiscraft.Core.database.ProfileManager;
import net.pontiscraft.Core.game.GameManager;
import net.pontiscraft.Core.server.ServerManager;

public class PontisAPI {

    @Getter  private static PontisAPI pontisAPI;

    @Getter private final PontisCore spigotCore;
    @Getter private final DatabaseManager databaseManager;
    @Getter private final LeaderboardManager leaderboardManager;
    @Getter private final ProfileManager profileManager;

    @Setter @Getter private ServerManager serverManager;
    @Setter @Getter private GameManager gameManager;

    public PontisAPI(PontisCore spigotCore) {
        this.spigotCore = spigotCore;

        this.profileManager = new ProfileManager(this);
        this.databaseManager = new DatabaseManager(spigotCore, profileManager);
        this.leaderboardManager = new LeaderboardManager(this.databaseManager, profileManager);
    }

    public void setAPI(PontisAPI api) {
        pontisAPI = api;
    }

}
