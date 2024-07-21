package net.pontiscraft.Core.commands.socials;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class DiscordCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        commandSender.sendMessage(
                Component.text("Click ").color(ColorManager.GREEN)
                .append(Component.text("HERE").color(ColorManager.MAIN_PONTIS)
                .append(Component.text(" to go to discord.pontis.gg, our Discord server.").color(ColorManager.GREEN))).clickEvent(ClickEvent.clickEvent(ClickEvent.Action.OPEN_URL, "discord.pontis.gg")));
        return true;
    }
}
