package net.pontiscraft.Core.listeners.cloudnet;

import eu.cloudnetservice.driver.event.EventListener;
import eu.cloudnetservice.modules.bridge.event.BridgeProxyPlayerLoginEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentType;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.Bukkit;

public class PlayerCloudConnectListener {

    private final PontisAPI api;

    public PlayerCloudConnectListener(PontisAPI api) {
        this.api = api;
    }

    @EventListener
    public void handle(BridgeProxyPlayerLoginEvent event) {
        api.getDatabaseManager().getActiveBanDocument(event.cloudPlayer().uniqueId(), (document) -> {
            if (document == null) {
                return;
            }

            Punishment punishment = new Punishment(event.cloudPlayer().uniqueId()).fromDocument(document);
            punishment.showPunishment();
        });
    }
}
