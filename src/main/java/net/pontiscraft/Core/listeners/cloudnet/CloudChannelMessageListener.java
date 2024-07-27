package net.pontiscraft.Core.listeners.cloudnet;

import eu.cloudnetservice.driver.event.EventListener;
import eu.cloudnetservice.driver.event.events.channel.ChannelMessageReceiveEvent;
import eu.cloudnetservice.driver.service.ServiceInfoSnapshot;
import eu.cloudnetservice.modules.bridge.player.CloudPlayer;
import eu.cloudnetservice.modules.bridge.player.NetworkServiceInfo;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentType;
import net.pontiscraft.Core.utils.ColorManager;
import org.bson.Document;
import org.bukkit.entity.Player;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static net.pontiscraft.Core.commands.staff.StaffchatCommand.StaffChatMessage;

@AllArgsConstructor
public class CloudChannelMessageListener {

    private final PontisAPI api;

    @EventListener
    public void handle(ChannelMessageReceiveEvent event) {
        if (!event.channel().equals("pontiscore")) return;

        switch (event.message().toLowerCase()) {
            case "staff_chat_message" -> {
                String name = new String(event.content().readByteArray(), StandardCharsets.UTF_8);
                String message = event.content().readString();
                String service = event.content().readDataBuf().readString();

                Component scMessage = StaffChatMessage(name, message, service);
                api.getSpigotCore().getServer().getOnlinePlayers().stream().filter(op -> op.hasPermission("rank.designer")).forEach(staff -> {
                    staff.sendMessage(scMessage);
                });
            }
        }
    }

}
