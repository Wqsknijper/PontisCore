package net.pontiscraft.Core.listeners;

import eu.cloudnetservice.driver.event.Event;
import eu.cloudnetservice.driver.event.EventListener;
import eu.cloudnetservice.modules.bridge.event.BridgeProxyPlayerLoginEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.data.GameProfile;
import net.pontiscraft.Core.events.PlayerDeathEvent;
import net.pontiscraft.Core.server.ServerSettings;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentType;
import net.pontiscraft.Core.utils.ColorManager;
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

    @EventListener
    public void onConnect(BridgeProxyPlayerLoginEvent event) {
        api.getDatabaseManager().getActivePunishmentDocument(event.cloudPlayer().uniqueId(), (document) -> {
            if (document == null) return;

            Punishment punishment = new Punishment(event.cloudPlayer().uniqueId()).fromDocument(document);

            if (punishment.getType() == PunishmentType.BAN)
                PontisAPI.getPontisAPI().getCloudPlayerManager().playerExecutor(punishment.getUuid()).kick(
                        Component.text("Pontis").color(ColorManager.MAIN_PONTIS).decorate(TextDecoration.BOLD)
                                .append(Component.newline())
                                .append(Component.newline())
                                .append(Component.text("You are currently banned from the server").color(ColorManager.LIGHT_RED))
                                .append(Component.newline())
                                .append(Component.newline())
                                .append(Component.text("Reason: ").color(ColorManager.GRAY))
                                .append(Component.text(punishment.getReason()).color(ColorManager.WHITE))
                                .append(Component.newline())
                                .append(Component.text("Duration: ").color(ColorManager.GRAY))
                                .append(Component.text(punishment.calculateDuration()).color(ColorManager.WHITE))
                                .append(Component.newline())
                                .append(Component.newline())
                                .append(Component.text("Unfair? Appeal in our Discord:").color(ColorManager.SECONDARY_PONTIS))
                                .append(Component.newline())
                                .append(Component.text("discord.pontis.gg").color(ColorManager.BLUE))
                );
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        event.joinMessage(null);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (api.getServerManager().getServerSettings().teleportToLobbyOnJoinSetting())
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
