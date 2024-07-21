package net.pontiscraft.Core.commands.game;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CoinsCommand implements CommandExecutor {

    private final PontisCore core;
    public CoinsCommand(PontisCore core) {
        this.core = core;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (!(commandSender instanceof Player p)) {
            return false;
        }

        long coins = core.getPontisAPI().getProfileManager().getProfile(p).getEconomyProfile().getCoins();
        commandSender.sendMessage(Component.text("You currently have ").color(ColorManager.GREEN).append(Component.text((int) coins).color(ColorManager.YELLOW).decorate(TextDecoration.BOLD)).append(Component.text(" coins!").color(ColorManager.GREEN)));

        return true;
    }
}
