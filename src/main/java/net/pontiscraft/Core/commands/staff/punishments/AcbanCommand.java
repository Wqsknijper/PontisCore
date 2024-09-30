package net.pontiscraft.Core.commands.staff.punishments;

import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.PlayerProfile;
import net.pontiscraft.Core.staff.punishments.PunishmentTrack;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

@AllArgsConstructor
public class AcbanCommand implements CommandExecutor {
    private final PontisAPI api;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) return false;

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) return false;

        if (!target.hasPermission("rank.designer"))
            PunishCommand.punish(target, sender, PunishmentTrack.CHEATING, args.length == 1 ? null : String.join(" ", Arrays.copyOfRange(args, 1, args.length)), String.valueOf(target.getAddress()));

        api.getSpigotCore().getServer().broadcast(Component.empty()
                .append(Component.newline())
                .append(Component.text("AntiCheat").color(ColorManager.LIGHT_RED))
                .append(Component.space())
                .append(Component.text(target.getName()).color(ColorManager.WHITE))
                .append(Component.space())
                .append(Component.text("has been removed from your game for cheating!").color(ColorManager.SECONDARY_PONTIS))
                .append(Component.newline())
        );

        return true;
    }
}
