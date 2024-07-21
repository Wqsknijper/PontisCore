package net.pontiscraft.Core.commands.staff;

import eu.cloudnetservice.modules.bridge.player.CloudPlayer;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class KickCommand implements CommandExecutor {

    private final PontisAPI api;
    public KickCommand(PontisAPI api) {
        this.api = api;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("rank.trainee")) return false;

        if (args.length == 0) return false;

        CloudPlayer cp = api.getCloudPlayerManager().firstOnlinePlayer(args[0]);
        if (cp == null) return false;

        api.getCloudPlayerManager().playerExecutor(cp.uniqueId()).kick(
                Component.text("You were kicked from Pontis:\n").color(ColorManager.LIGHT_RED)
                        .append(Component.text(args.length == 1 ? "No reason submitted" : String.join(" ", Arrays.copyOfRange(args, 1, args.length))).color(ColorManager.WHITE))
        );

        return true;
    }
}
