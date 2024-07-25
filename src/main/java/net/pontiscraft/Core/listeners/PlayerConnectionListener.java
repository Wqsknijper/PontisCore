package net.pontiscraft.Core.listeners;

import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.data.GameProfile;
import net.pontiscraft.Core.events.PlayerDeathEvent;
import net.pontiscraft.Core.server.ServerSettings;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class PlayerConnectionListener implements Listener {

    private final PontisCore pontisCore;
    private final PontisAPI api;
    public PlayerConnectionListener(PontisCore core) {
        this.pontisCore = core;
        this.api = core.getPontisAPI();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        event.joinMessage(null);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!event.getPlayer().isOnline()) {
                    this.cancel();
                    return;
                }

                if (api.getServerManager().getServerSettings().teleportToLobbyOnJoinSetting() && event.getPlayer().isOnline())
                    api.getServerManager().teleportToLobby(event.getPlayer());
            }
        }.runTaskLater(pontisCore, 3);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        event.quitMessage(null);

        api.getProfileManager().getProfile(event.getPlayer()).getPlayerProfile().getTablistManager().end();

        if (api.getServerManager().getServerSettings().serverType() != ServerSettings.ServerType.GAME) return;
        GameProfile gameProfile = api.getProfileManager().getProfile(event.getPlayer()).getGameProfile();

        if (!gameProfile.isInGame())
            gameProfile.updateSlots();

        if (!gameProfile.isInCombat()) return;

        PlayerDeathEvent deathEvent = new PlayerDeathEvent(gameProfile.getLastCombat(), event.getPlayer());
        deathEvent.callEvent();
    }

}
