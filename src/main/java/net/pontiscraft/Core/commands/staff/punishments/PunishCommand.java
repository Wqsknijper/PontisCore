package net.pontiscraft.Core.commands.staff.punishments;

import eu.cloudnetservice.driver.channel.ChannelMessage;
import eu.cloudnetservice.driver.document.property.DocProperty;
import eu.cloudnetservice.driver.network.buffer.DataBuf;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.staff.punishments.TrackPunishment;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentTrack;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

public class PunishCommand  implements CommandExecutor {

    private final PontisAPI api;
    public PunishCommand(PontisAPI api) {
        this.api = api;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (args.length < 2) return false;

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);

        Optional<PunishmentTrack> optTrack = PunishmentTrack.fromString(args[1]);
        if (optTrack.isEmpty()) return false;

        PunishmentTrack track = optTrack.get();
        if (track == PunishmentTrack.DOXING && !sender.hasPermission("rank.srmod")) {
            sender.sendMessage(Component.text("You do not have permission to ban for doxing, you need to be at least senior moderator.").color(ColorManager.LIGHT_RED));
            return true;
        }

        if (track == PunishmentTrack.NETWORK_BAN && !sender.hasPermission("rank.owner")) {
            sender.sendMessage(Component.text("You do not have permission to ban for doxing, you need to be at least owner.").color(ColorManager.LIGHT_RED));
            return true;
        }

        PontisAPI.getPontisAPI().getDatabaseManager().getPlayerProfileDocument(target.getUniqueId(), (doc) -> {
            String current_ip = "0.0.0.0";
            if (doc != null) current_ip = (String) doc.getOrDefault("last_ip", current_ip);
            if (target.isOnline()) current_ip = target.getPlayer().getAddress().getHostString();

            punish(target, sender, track, args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : null, current_ip);
        });

        return true;
    }

    public static void punish(OfflinePlayer target, CommandSender sender, PunishmentTrack track, @Nullable String reason, String ip) {
        sender.sendMessage(Component.empty().append(Component.text("Punishing " + target.getName() + " for: ").color(ColorManager.SECONDARY_PONTIS)).append(Component.text(track.name()).color(ColorManager.WHITE)));
        PontisAPI.getPontisAPI().getDatabaseManager().getTotalPunishmentsOfTrack(target.getUniqueId(), track, (amount) -> {
            TrackPunishment examplePunishment = track.getNext(amount);

            Punishment punishment = new Punishment(target.getUniqueId());
            punishment.setUsername(target.getName());
            if (target.isOnline())
                punishment.setIp(target.getPlayer().getAddress().toString());

            punishment.setType(examplePunishment.type());
            punishment.setFollowedTrack(track);

            punishment.setReason(track.getReason());
            if (reason != null)
                punishment.setReason(reason);

            punishment.setStartDate(new Date());
            punishment.setEndDate(Date.from(new Date().toInstant().plus(examplePunishment.duration())));
            punishment.setExpiryDate(punishment.getEndDate());
            punishment.setActive(true);
            if (sender instanceof Player player) {
                punishment.setPunisherUUID(player.getUniqueId());
                punishment.setPunisherName(player.getName());
            } else {
                punishment.setPunisherUUID(UUID.fromString("069a79f4-44e9-4726-a5be-fca90e38aaf5"));
                punishment.setPunisherName("AntiCheat");
            }

            punishment.issue();

            ChannelMessage.builder()
                    .channel("pontiscore")
                    .message("staff_punishment_announce")
                    .buffer(
                            DataBuf.empty()
                                    .writeByteArray(punishment.getDuration().getBytes(StandardCharsets.UTF_8))
                                    .writeString(punishment.getPunisherName())
                                    .writeDataBuf(
                                            DataBuf.empty()
                                                    .writeString(punishment.getReason())
                                                    .writeByteArray(punishment.getPunisherName().getBytes(StandardCharsets.UTF_8))
                                                    .writeObject(punishment.getType().toString())
                                    )
                    )
                    .targetAll()
                    .build()
                    .send();
        });
    }
}
