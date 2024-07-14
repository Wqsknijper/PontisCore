package net.pontiscraft.Core.listeners;

import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.server.ServerSettings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class PlayerInteractionListener implements Listener {

    private final PontisCore spigotCore;
    public PlayerInteractionListener(PontisCore spigotCore) {
        this.spigotCore = spigotCore;
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (spigotCore.getPontisAPI().getServerManager().getServerSettings().serverType() != ServerSettings.ServerType.GAME) return;

        event.setCancelled(!spigotCore.getPontisAPI().getGameManager().getGameSettings().isAllowDrops());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!spigotCore.getPontisAPI().getServerManager().getServerSettings().allowInteractionsSetting() && event.getAction().isRightClick() && !event.hasBlock())
            event.setCancelled(true);
    }

}
