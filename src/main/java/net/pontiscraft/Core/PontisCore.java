package net.pontiscraft.Core;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.ViaAPI;
import eu.cloudnetservice.driver.event.EventManager;
import lombok.Getter;
import lombok.SneakyThrows;
import net.kyori.adventure.text.Component;
import net.luckperms.api.LuckPerms;
import net.pontiscraft.Core.commands.communication.RespondCommand;
import net.pontiscraft.Core.commands.communication.TellCommand;
import net.pontiscraft.Core.commands.development.ForcestopCommand;
import net.pontiscraft.Core.commands.game.CoinsCommand;
import net.pontiscraft.Core.commands.game.KillCommand;
import net.pontiscraft.Core.commands.development.LeaderboardCommand;
import net.pontiscraft.Core.commands.socials.DiscordCommand;
import net.pontiscraft.Core.commands.staff.KickCommand;
import net.pontiscraft.Core.commands.staff.StaffchatCommand;
import net.pontiscraft.Core.commands.staff.punishments.*;
import net.pontiscraft.Core.configuration.ConfigLoader;
import net.pontiscraft.Core.listeners.*;
import net.pontiscraft.Core.listeners.cloudnet.CloudChannelMessageListener;
import net.pontiscraft.Core.listeners.cloudnet.PlayerCloudConnectListener;
import net.pontiscraft.Core.ranks.ChatListener;
import net.pontiscraft.Core.utils.ColorManager;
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

    @Override
    public void onDisable() {
        getServer().getOnlinePlayers().forEach(player -> {
            player.kick(Component.text("Our core is being disabled, if this issue persists please report to an administrator.").color(ColorManager.LIGHT_RED));
        });

        if (getPontisAPI().getDatabaseManager().getMongoClient() != null) {
            getPontisAPI().getDatabaseManager().getMongoClient().close();
        }
    }

    private void registerCommands() {
        getServer().getPluginCommand("kill").setExecutor(new KillCommand(this));

        getServer().getPluginCommand("forcestop").setExecutor(new ForcestopCommand(this));

        getServer().getPluginCommand("leaderboard").setExecutor(new LeaderboardCommand(this));

        getServer().getPluginCommand("coins").setExecutor(new CoinsCommand(this));

        getServer().getPluginCommand("discord").setExecutor(new DiscordCommand());

        getServer().getPluginCommand("tell").setExecutor(new TellCommand(this));

        getServer().getPluginCommand("respond").setExecutor(new RespondCommand(this));

        getServer().getPluginCommand("kick").setExecutor(new KickCommand(this.pontisAPI));

        getServer().getPluginCommand("punish").setExecutor(new PunishCommand(this.pontisAPI));
        getServer().getPluginCommand("punish").setTabCompleter(new PunishTabCompleter(this.pontisAPI));

        getServer().getPluginCommand("gettrack").setExecutor(new GetTrackCommand(this.pontisAPI));
        getServer().getPluginCommand("gettrack").setTabCompleter(new GetTrackTabCompleter(this.pontisAPI));

        getServer().getPluginCommand("history").setExecutor(new HistoryCommand(this.pontisAPI));

        getServer().getPluginCommand("acban").setExecutor(new AcbanCommand(this.pontisAPI));

        getServer().getPluginCommand("staffchat").setExecutor(new StaffchatCommand(this.pontisAPI));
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

        // CloudNet
        EventManager eventManager = pontisAPI.getLayer().instance(EventManager.class);
        eventManager.registerListener(new PlayerCloudConnectListener(pontisAPI));
        eventManager.registerListener(new CloudChannelMessageListener(pontisAPI));
    }
}
