package net.pontiscraft.Core.commands.communication;

import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.data.PlayerProfile;
import net.pontiscraft.Core.utils.ColorManager;
import net.pontiscraft.Core.utils.GeneralUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class TellCommand implements CommandExecutor {

    private final PontisCore core;
    public TellCommand(PontisCore core) {
        this.core = core;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(s instanceof Player sender)) return false;

        if (args.length < 2) return false;

        Player receiver = core.getServer().getPlayer(args[0]);
        if (receiver == null) return false;

        if (receiver.equals(sender)) {
            sender.sendMessage(Component.text("You should start making friends frfr").color(ColorManager.LIGHT_RED));
            return true;
        }

        GeneralUtil.sendPrivateMessage(sender, receiver, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));

        return true;
    }
}
