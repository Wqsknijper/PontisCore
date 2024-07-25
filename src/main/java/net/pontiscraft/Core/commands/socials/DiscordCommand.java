package net.pontiscraft.Core.commands.socials;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class DiscordCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        commandSender.sendMessage(Component.empty()
                .append(Component.text("Click ").color(ColorManager.GREEN))
                .append(Component.text("HERE").color(ColorManager.SECONDARY_PONTIS).clickEvent(ClickEvent.clickEvent(ClickEvent.Action.OPEN_URL, "https://discord.pontis.gg/")).hoverEvent(HoverEvent.showText(Component.text("Click to go to discord.pontis.gg!").color(ColorManager.SECONDARY_PONTIS))))
                .append(Component.text(" to join our Discord server.").color(ColorManager.GREEN)));

        return true;
    }
}
