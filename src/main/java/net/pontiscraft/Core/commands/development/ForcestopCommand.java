package net.pontiscraft.Core.commands.development;

import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

public class ForcestopCommand implements CommandExecutor {

    private final PontisCore core;
    public ForcestopCommand(PontisCore core) {
        this.core = core;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (!commandSender.hasPermission("rank.admin")) return false;

        core.getServer().setWhitelist(true);

        core.getServer().broadcast(Component.text("\n\nRestarting the server.\nRestart procedure started. Nobody in, everybody out! kicking all players!\n\n").color(ColorManager.SECONDARY_PONTIS));

        new BukkitRunnable() {
            @Override
            public void run() {
                int index = 0;
                for (Player onlinePlayer : core.getServer().getOnlinePlayers()) {
                    if (onlinePlayer == commandSender) continue;

                    commandSender.sendMessage(Component.text("Kicking " + onlinePlayer.getName()).color(ColorManager.GREEN));
                    core.getPontisAPI().getCloudPlayerManager().playerExecutor(onlinePlayer.getUniqueId()).kick(Component.text("We are restarting this server! It'll probably be back soon, don't worry :)").color(ColorManager.NOT_ALLOWED));
                }

                if (commandSender instanceof Player player) core.getPontisAPI().getCloudPlayerManager().playerExecutor(player.getUniqueId()).kick(Component.text("All players were kicked, you were kicked as last. You should feel special.\n\nAtleast you're special to me.\n\nSee you back soon!").color(ColorManager.SECONDARY_PONTIS));

                core.getServer().shutdown();
            }
        }.runTaskLater(core, 60);

        return true;
    }
}
