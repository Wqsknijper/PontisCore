package net.pontiscraft.Core.commands.staff;

import eu.cloudnetservice.driver.channel.ChannelMessage;
import eu.cloudnetservice.driver.network.buffer.DataBuf;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;

@AllArgsConstructor
public class StaffchatCommand implements CommandExecutor {

    private final PontisAPI api;

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p) {
            ChannelMessage.builder()
                    .channel("pontiscore")
                    .message("staff_chat_message")
                    .buffer(DataBuf.empty().writeByteArray(p.getName().getBytes(StandardCharsets.UTF_8)).writeString(String.join(" ", strings)).writeDataBuf(DataBuf.empty().writeString(api.getCloudPlayerManager().onlinePlayer(p.getUniqueId()).connectedService().serverName())))
                    .targetAll()
                    .build()
                    .send();

            return true;
        }

        return false;
    }

    public static Component StaffChatMessage(String sender, String message, String service) {
        return Component.empty()
                .append(Component.text("(" + service + ")").color(ColorManager.SECONDARY_PONTIS))
                .append(Component.space())
                .append(Component.text(sender).color(ColorManager.YELLOW))
                .append(Component.text(":").color(ColorManager.WHITE))
                .append(Component.space())
                .append(Component.text(message).color(ColorManager.WHITE));
    }

}
