package net.pontiscraft.Core.commands;

import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.database.DatabaseSorting;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class LeaderboardCommand implements CommandExecutor {

    private final PontisCore core;

    public LeaderboardCommand(PontisCore core) {
        this.core = core;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (!commandSender.hasPermission("rank.trainee")) return false;

        if (strings.length == 3) {
            try {
                int limit = Integer.parseInt(strings[2]);
                commandSender.sendMessage(Component.text("Fetching top " + limit + " players for profile " + strings[0] + " and statistic " + strings[1]).color(ColorManager.ORANGE));

                core.getPontisAPI().getLeaderboardManager().getTopPlayers(strings[0], strings[1], limit, DatabaseSorting.DESCENDING, topPlayers -> {
                    // Debug log
                    System.out.println("Top players callback called with players: " + topPlayers);

                    if (topPlayers == null || topPlayers.isEmpty()) {
                        commandSender.sendMessage(Component.text("No players found for the given profile and statistic.").color(ColorManager.NOT_ALLOWED));
                        return;
                    }

                    commandSender.sendMessage(Component.text("Top " + strings[2] + " players on profile " + strings[0] + " and statistic " + strings[1] + ":").color(ColorManager.ORANGE));
                    for (int i = 0; i < topPlayers.size(); i++) {
                        commandSender.sendMessage(Component.text("#" + (i + 1) + " " + topPlayers.get(i)).color(ColorManager.GREEN));
                    }
                });
                return true;
            } catch (NumberFormatException e) {
                commandSender.sendMessage(Component.text("Could not parse " + strings[2] + " to limit as integer.").color(ColorManager.NOT_ALLOWED));
            } catch (Exception e) {
                commandSender.sendMessage(Component.text("Exception thrown while running /leaderboard:\n" + e.getMessage()).color(ColorManager.NOT_ALLOWED));
                e.printStackTrace();
            }
        } else {
            return false;
        }

        return false;
    }
}
