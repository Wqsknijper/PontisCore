package net.pontiscraft.Core.listeners;

import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.server.ServerSettings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class PlayerFoodLevelListener implements Listener {

    private final PontisCore spigotCore;
    public PlayerFoodLevelListener(PontisCore spigotCore) {
        this.spigotCore = spigotCore;
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (spigotCore.getPontisAPI().getServerManager().getServerSettings().serverType() != ServerSettings.ServerType.GAME) return;

        event.setCancelled(!spigotCore.getPontisAPI().getGameManager().getGameSettings().isAllowHunger());
    }

}
