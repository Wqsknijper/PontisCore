package net.pontiscraft.Core.commands.communication;

import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.utils.ColorManager;
import net.pontiscraft.Core.utils.GeneralUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class RespondCommand implements CommandExecutor {

    private final PontisCore core;
    public RespondCommand(PontisCore core) {
        this.core = core;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(s instanceof Player sender)) return false;

        if (args.length == 0) return false;

        Player receiver = core.getPontisAPI().getProfileManager().getProfile(sender).getPlayerProfile().getLastMessaged();
        if (receiver == null || !receiver.isOnline()) {
            sender.sendMessage(Component.text("There is no one to answer D:").color(ColorManager.LIGHT_RED));
            return true;
        }

        GeneralUtil.sendPrivateMessage(sender, receiver, String.join(" ", args));

        return true;
    }
}
