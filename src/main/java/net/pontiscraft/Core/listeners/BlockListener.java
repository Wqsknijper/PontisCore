package net.pontiscraft.Core.listeners;

import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.server.ServerSettings;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitScheduler;

public class BlockListener implements Listener {

    private final PontisCore spigotCore;
    public BlockListener(PontisCore spigotCore) {
        this.spigotCore = spigotCore;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (spigotCore.getPontisAPI().getServerManager().getServerSettings().serverType() != ServerSettings.ServerType.GAME) return;

        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        if (!event.getBlock().getState().getMetadata("builtByPlayer").isEmpty()) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(Component.text("You may not break blocks that weren't placed during the game.").color(ColorManager.NOT_ALLOWED));
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        if (spigotCore.getPontisAPI().getServerManager().getServerSettings().serverType() != ServerSettings.ServerType.GAME) return;

        if (event.getBlock().getLocation().getY() > spigotCore.getPontisAPI().getGameManager().getGameSettings().getMaxBuildHeight())
            event.setCancelled(true);

        Location blockLoc = event.getBlock().getLocation();
        Location centerSpawn = spigotCore.getPontisAPI().getGameManager().getConfiguratedSpawns().get("_center");
        blockLoc.setY(centerSpawn.getY());

        long decaySetting = spigotCore.getPontisAPI().getGameManager().getGameSettings().getBlockDecaySetting();
        BukkitScheduler scheduler = spigotCore.getServer().getScheduler();

        scheduler.scheduleSyncDelayedTask(spigotCore, () -> {
            if (event.getBlock().getType() == Material.AIR) return;

            event.getBlock().setType(Material.BLUE_STAINED_GLASS);
            scheduler.scheduleSyncDelayedTask(spigotCore, () -> {
                event.getBlock().setType(Material.AIR);
            }, decaySetting/4);
        }, decaySetting/4*3);

        if (centerSpawn.distance(blockLoc) > spigotCore.getPontisAPI().getGameManager().getGameSettings().getMaxBuildDistanceFromCenter())
            event.setCancelled(true);

        if (!event.isCancelled())
            event.getBlock().getState().setMetadata("builtByPlayer", new FixedMetadataValue(spigotCore, event.getPlayer()));
    }

}
