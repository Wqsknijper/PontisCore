package net.pontiscraft.Core;

import lombok.Getter;
import lombok.Setter;
import net.pontiscraft.Core.database.DatabaseManager;
import net.pontiscraft.Core.game.GameManager;
import net.pontiscraft.Core.database.ProfileManager;
import net.pontiscraft.Core.server.ServerManager;

public class PontisAPI {

    @Getter  private static PontisAPI pontisAPI;

    @Getter private final PontisCore spigotCore;
    @Getter private final DatabaseManager databaseManager;

    @Setter @Getter private ServerManager serverManager;
    @Setter @Getter private GameManager gameManager;


    @Getter private final ProfileManager profileManager = new ProfileManager(this);
    public PontisAPI(PontisCore spigotCore) {
        this.spigotCore = spigotCore;

        this.databaseManager = new DatabaseManager(spigotCore);
    }

    public void setAPI(PontisAPI api) {
        pontisAPI = api;
    }

}
