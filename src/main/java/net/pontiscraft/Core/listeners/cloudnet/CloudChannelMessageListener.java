package net.pontiscraft.Core.listeners.cloudnet;

import eu.cloudnetservice.driver.event.EventListener;
import eu.cloudnetservice.driver.event.events.channel.ChannelMessageReceiveEvent;
import eu.cloudnetservice.driver.network.buffer.DataBuf;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.staff.punishments.PunishmentType;
import net.pontiscraft.Core.utils.ColorManager;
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
            case "staff_punishment_update" -> {
                UUID uuid = event.content().readUniqueId();

                Player target = api.getSpigotCore().getServer().getPlayer(uuid);
                if (target == null) return;

                PunishmentType type = PunishmentType.valueOf(event.content().readString().toUpperCase());
                api.getProfileManager().getProfile(target).getPlayerProfile().checkPunishment(type);
            }
            case "staff_punishment_announce" -> {
                DataBuf content = event.content();
                String duration = new String(content.readByteArray(), StandardCharsets.UTF_8);
                PontisAPI.log(duration);
                String punisher = content.readString();
                PontisAPI.log(punisher);
                String reason = content.readDataBuf().readString();
                PontisAPI.log(reason);
                String punished = new String(content.readDataBuf().readByteArray(), StandardCharsets.UTF_8);
                PontisAPI.log(punished);
                String type = content.readDataBuf().readObject(String.class);
                PontisAPI.log(type);

                api.getSpigotCore().getServer().getOnlinePlayers().stream().filter(p -> p.hasPermission("rank.designer")).forEach(p -> p.sendMessage(Component.empty()
                        .append(Component.text("Punishments").color(ColorManager.LIGHT_RED).decorate(TextDecoration.BOLD))
                        .append(Component.space())
                        .append(Component.text(punished).color(ColorManager.WHITE))
                        .append(Component.space())
                        .append(Component.text("received a").color(ColorManager.SECONDARY_PONTIS))
                        .append(Component.space())
                        .append(Component.text(type).color(ColorManager.WHITE))
                        .append(Component.space())
                        .append(Component.text("by").color(ColorManager.SECONDARY_PONTIS))
                        .append(Component.space())
                        .append(Component.text(punisher).color(ColorManager.WHITE))
                        .append(Component.space())
                        .append(Component.text("for").color(ColorManager.SECONDARY_PONTIS))
                        .append(Component.space())
                        .append(Component.text(reason).color(ColorManager.WHITE))
                        .append(Component.space())
                        .append(Component.text("during").color(ColorManager.SECONDARY_PONTIS))
                        .append(Component.space())
                        .append(Component.text(duration).color(ColorManager.WHITE))
                ));
            }
        }
    }

}
