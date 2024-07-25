package net.pontiscraft.Core.commands.staff.punishments;

import lombok.AllArgsConstructor;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.staff.punishments.PunishmentTrack;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class PunishTabCompleter implements TabCompleter {

    private final PontisAPI api;
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        List<String> tab = new ArrayList<>();

        if (args.length == 1) { // arg[0]
            String partialName = args[0].toLowerCase();
            for (Player onlinePlayer : sender.getServer().getOnlinePlayers()) {
                if (onlinePlayer.getName().toLowerCase().startsWith(partialName)) {
                    tab.add(onlinePlayer.getName());
                }
            }
        } else if (args.length == 2) { // arg[1]
            String partialTrack = args[1].toUpperCase();
            for (PunishmentTrack track : PunishmentTrack.values()) {
                if (track.name().startsWith(partialTrack)) {
                    tab.add(track.name());
                }
            }
        }

        return tab;
    }

}
