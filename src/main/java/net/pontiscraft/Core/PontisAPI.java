package net.pontiscraft.Core;

import dev.derklaro.aerogel.Injector;
import eu.cloudnetservice.driver.inject.InjectionLayer;
import eu.cloudnetservice.driver.registry.ServiceRegistry;
import eu.cloudnetservice.modules.bridge.player.PlayerManager;
import lombok.Getter;
import lombok.Setter;
import net.pontiscraft.Core.data.LeaderboardManager;
import net.pontiscraft.Core.database.DatabaseManager;
import net.pontiscraft.Core.database.ProfileManager;
import net.pontiscraft.Core.game.GameManager;
import net.pontiscraft.Core.server.ServerManager;
import org.bukkit.Bukkit;

public class PontisAPI {

    @Getter  private static PontisAPI pontisAPI;

    @Getter private final PontisCore spigotCore;
    @Getter private final DatabaseManager databaseManager;
    @Getter private final LeaderboardManager leaderboardManager;
    @Getter private final ProfileManager profileManager;

    @Getter private final PlayerManager cloudPlayerManager;

    @Setter @Getter private ServerManager serverManager;
    @Setter @Getter private GameManager gameManager;

    @Getter private final InjectionLayer<Injector> layer;

    public PontisAPI(PontisCore spigotCore) {
        this.spigotCore = spigotCore;

        this.layer = InjectionLayer.ext();
        ServiceRegistry serviceRegistry = layer.instance(ServiceRegistry.class);

        this.cloudPlayerManager = serviceRegistry.firstProvider(PlayerManager.class);

        this.profileManager = new ProfileManager(this);
        this.databaseManager = new DatabaseManager(spigotCore);
        this.leaderboardManager = new LeaderboardManager(this.databaseManager, profileManager);
    }

    public static void log(String message) {
        PontisAPI.getPontisAPI().getSpigotCore().getServer().getLogger().info(message);
    }

    public void setAPI(PontisAPI api) {
        pontisAPI = api;
    }

}
