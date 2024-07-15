package net.pontiscraft.Core;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.ViaAPI;
import lombok.Getter;
import lombok.SneakyThrows;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.CitizensPlugin;
import net.luckperms.api.LuckPerms;
import net.pontiscraft.Core.commands.ForcestopCommand;
import net.pontiscraft.Core.commands.KillCommand;
import net.pontiscraft.Core.configuration.ConfigLoader;
import net.pontiscraft.Core.listeners.*;
import net.pontiscraft.Core.ranks.ChatListener;
import net.pontiscraft.Core.ranks.TablistManager;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class PontisCore extends JavaPlugin {

    private PontisAPI pontisAPI;
    private ViaAPI<Player> via;
    private ConfigLoader coreConfigLoader;
    private FileConfiguration coreConfig;
    private LuckPerms luckPermsAPI;

    @SneakyThrows
    @Override
    public void onEnable() {
        this.coreConfigLoader = new ConfigLoader(this);
        this.coreConfig = this.coreConfigLoader.loadConfig();

        this.pontisAPI = new PontisAPI(this);
        this.pontisAPI.setAPI(this.pontisAPI);

        if (!this.coreConfig.getString("connection-string").matches("mongodb://(?:[^:]+:(?:[^@]+)?@)?(?:[^/]+|/.+.sock?,?)+(?:/([^/. \"*<>:|?]*))?(?:\\?(?:(.+=.+)&?)+)*"))
            throw new InvalidConfigurationException("Mongo connection string missing...");

        this.via = Via.getAPI();
        RegisteredServiceProvider<LuckPerms> provider = getServer().getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            this.luckPermsAPI = provider.getProvider();
        }

        registerListeners();
        registerCommands();
    }

    private void registerCommands() {
        getServer().getPluginCommand("kill").setExecutor(new KillCommand(this));
        getServer().getPluginCommand("forcestop").setExecutor(new ForcestopCommand(this));
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerConnectionListener(this), this);
        pm.registerEvents(new PlayerDamageListener(this), this);
        pm.registerEvents(new PlayerInteractionListener(this), this);
        pm.registerEvents(new PlayerFoodLevelListener(this), this);
        pm.registerEvents(new BlockListener(this), this);
        pm.registerEvents(new PlayerDeathListener(this.pontisAPI), this);
        pm.registerEvents(new ChatListener(this.pontisAPI), this);
        pm.registerEvents(new NPCClickListener(), this);
    }

}
