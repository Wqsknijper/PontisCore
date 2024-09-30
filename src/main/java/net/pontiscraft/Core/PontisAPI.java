package net.pontiscraft.Core;

import dev.derklaro.aerogel.Injector;
import eu.cloudnetservice.driver.inject.InjectionLayer;
import eu.cloudnetservice.driver.registry.ServiceRegistry;
import eu.cloudnetservice.modules.bridge.player.PlayerManager;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.data.LeaderboardManager;
import net.pontiscraft.Core.database.DatabaseManager;
import net.pontiscraft.Core.database.ProfileManager;
import net.pontiscraft.Core.game.GameManager;
import net.pontiscraft.Core.server.LobbyItem;
import net.pontiscraft.Core.server.ServerManager;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.List;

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

        this.serverManager = new ServerManager(spigotCore, this.profileManager) {
            @Override
            public void initiateLobbyItems() {
                LobbyItem[] lb = getDefaultLobbyItems();
                lb[0] = new LobbyItem(new ItemStack(Material.STICK), "NO_SM");
                lb[0].item().editMeta(meta -> {
                    meta.displayName(Component.text("NO SERVER MANAGER").color(ColorManager.MAIN_PONTIS).decoration(TextDecoration.ITALIC, false));
                    meta.lore(List.of(Component.text("This item is given when there's no game plugin").color(ColorManager.GRAY).decoration(TextDecoration.ITALIC, false), Component.text("or server manager class at all loaded.").decoration(TextDecoration.ITALIC, false).color(ColorManager.GRAY)));
                    meta.addEnchant(Enchantment.DIG_SPEED, 1000, true);
                });

                setDefaultLobbyItems(lb);
            }
        };
    }

    public static void log(String message) {
        PontisAPI.getPontisAPI().getSpigotCore().getServer().getLogger().info(message);
    }

    public void setAPI(PontisAPI api) {
        pontisAPI = api;
    }

}
