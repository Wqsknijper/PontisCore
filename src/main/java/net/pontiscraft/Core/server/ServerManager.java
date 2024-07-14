package net.pontiscraft.Core.server;

import lombok.Getter;
import lombok.Setter;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.configuration.ConfigLoader;
import net.pontiscraft.Core.database.ProfileManager;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public abstract class ServerManager {

    @Getter @Setter private LobbyItem[] defaultLobbyItems = new LobbyItem[35];

    @Getter private final ConfigLoader configLoader;
    @Getter private final FileConfiguration config;
    @Getter private final ServerSettings serverSettings;

    private Location lobby;

    @Getter private final JavaPlugin main;
    @Getter private final ProfileManager profileManager;
    public ServerManager(JavaPlugin main, ProfileManager profileManager) {
        this.main = main;
        this.profileManager = profileManager;

        this.configLoader = new ConfigLoader(this.main);
        this.config = this.configLoader.loadConfig();

        this.serverSettings = new ServerSettings();
    }

    public abstract void initiateLobbyItems();

    public Location getLobbySpawn() {
        if (this.lobby == null) {
            this.lobby = PontisAPI.getPontisAPI().getGameManager().getConfiguratedSpawns().get("_lobby");
        }

        return this.lobby;
    }

    public void teleportToLobby(Player player) {
        player.teleport(this.getLobbySpawn());
        player.getInventory().clear();
    }
}
