package net.pontiscraft.Core.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.MainProfile;
import net.pontiscraft.Core.data.PlayerProfile;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentType;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class GeneralUtil {

    public static void sendPrivateMessage(Player sender, Player receiver, String message) {
        MainProfile profile = PontisAPI.getPontisAPI().getProfileManager().getProfile(sender);

        if (profile.getPlayerProfile().isAllowedToChat()) {
            sender.sendMessage(privateMessageComponent(receiver, message, false));
            receiver.sendMessage(privateMessageComponent(sender, message, true));

            PlayerProfile senderProfile = PontisAPI.getPontisAPI().getProfileManager().getProfile(sender).getPlayerProfile();
            PlayerProfile receiverProfile = PontisAPI.getPontisAPI().getProfileManager().getProfile(receiver).getPlayerProfile();

            senderProfile.setLastMessaged(receiver);
            receiverProfile.setLastMessaged(sender);
        } else if (profile.getPlayerProfile().getMute() == null) {
            sender.sendMessage(Component.text("An error occurred while attempting to load your chat-profile. Please try again and report to an administrator if it doesn't solve itself!").color(ColorManager.LIGHT_RED));
        } else {
            Punishment punishment = profile.getPlayerProfile().getMute();
            if (punishment.getType() == PunishmentType.MUTE && punishment.isActive())
                punishment.showPunishment();
        }
    }

    public static Component privateMessageComponent(Player player, String message, boolean receiver) {
        Component comp = Component.empty().append(Component.text("[MSG]").color(ColorManager.ORANGE).decorate(TextDecoration.BOLD).append(Component.space()));

        PlayerProfile playerProfile = PontisAPI.getPontisAPI().getProfileManager().getProfile(player).getPlayerProfile();

        if (receiver)
            comp = comp.append(Component.text(player.getName()).color(playerProfile.getDisplayNameRankColor()))
                            .append(Component.space())
                            .append(Component.text("->").color(ColorManager.WHITE))
                            .append(Component.space())
                            .append(Component.text("you").color(ColorManager.GRAY));

        else
            comp = comp.append(Component.text("You").color(ColorManager.GRAY))
                    .append(Component.space())
                    .append(Component.text("->").color(ColorManager.WHITE))
                    .append(Component.space())
                    .append(Component.text(player.getName()).color(playerProfile.getDisplayNameRankColor()));

        return comp
                .append(Component.text(":").color(ColorManager.WHITE))
                .append(Component.space())
                .append(Component.text(message).color(ColorManager.GRAY));
    }

    public static Date addDurationToDate(Date date, Duration duration) {
        Instant instant = date.toInstant();
        Instant newInstant = instant.plus(duration);
        return Date.from(newInstant);
    }

    public static String calculateDuration(LocalDateTime start, LocalDateTime expiry) {
        if (start.isAfter(expiry)) return "permanent";

        Duration duration = Duration.between(start, expiry);

        long days = duration.toDays();
        duration = duration.minusDays(days);
        long hours = duration.toHours();
        duration = duration.minusHours(hours);
        long minutes = duration.toMinutes();
        duration = duration.minusMinutes(minutes);
        long seconds = duration.getSeconds();

        // Build the result based on the presence of each time unit
        StringBuilder result = new StringBuilder();

        if (days > 0) {
            result.append(days).append(" days");
            if (hours > 0) {
                result.append(", ").append(hours).append(" hours");
            }
        } else if (hours > 0) {
            result.append(hours).append(" hours");
            if (minutes > 0) {
                result.append(", ").append(minutes).append(" minutes");
            }
        } else if (minutes > 0) {
            result.append(minutes).append(" minutes");
            if (seconds > 0) {
                result.append(", ").append(seconds).append(" seconds");
            }
        } else if (seconds > 0) {
            result.append(seconds).append(" seconds");
        }

        // Adjust the format to ensure we only show two units
        String[] parts = result.toString().split(", ");
        if (parts.length > 2) {
            result = new StringBuilder(parts[0] + " and " + parts[1]);
        } else if (parts.length == 2) {
            result = new StringBuilder(parts[0] + " and " + parts[1]);
        }

        return result.toString();
    }

    public static LocalDateTime convertToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }
}
