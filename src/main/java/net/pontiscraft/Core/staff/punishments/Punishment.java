package net.pontiscraft.Core.staff.punishments;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.PlayerProfile;
import net.pontiscraft.Core.utils.ColorManager;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

public class Punishment {

    @Getter ObjectId id;
    @Setter @Getter UUID uuid;
    @Setter @Getter String username;

    @Setter @Getter String reason;
    @Setter @Getter Date startDate;
    @Setter @Getter Date endDate;
    @Setter @Getter Date expiryDate;
    @Setter @Getter Boolean active;
    @Setter @Getter PunishmentType type;

    @Setter @Getter UUID punisherUUID;
    @Setter @Getter String punisherName;

    private Punishment() {

    }

    public Punishment(UUID uuid) {
        super();

        this.uuid = uuid;
        this.username = "unknown";
    }

    public Punishment(Player player) {
        super();

        this.uuid = player.getUniqueId();
        this.username = player.getName();
    }

    public void issue() {
        PontisAPI.getPontisAPI().getDatabaseManager().storePunishmentDocument(this, this.toDocument(), (succes) -> {
            OfflinePlayer punisher = Bukkit.getOfflinePlayer(this.punisherUUID);
            if (succes) {
                if (punisher.isOnline())
                    ((Player) punisher).sendMessage(Component.text("Punishment issued!").color(ColorManager.GREEN));
            } else {
                if (punisher.isOnline())
                    ((Player) punisher).sendMessage(Component.text("Error occurred!").color(ColorManager.NOT_ALLOWED));
            }

            OfflinePlayer punished = Bukkit.getOfflinePlayer(this.uuid);
            if (punished.isOnline() && punished.getPlayer() != null) {
                Player player = punished.getPlayer();
                if (type == PunishmentType.MUTE) {
                    // MUTE
                    PlayerProfile profile = PontisAPI.getPontisAPI().getProfileManager().getProfile(player).getPlayerProfile();
                    profile.setAllowedToChat(false);
                    profile.setPunishment(this);
                } else if (type == PunishmentType.BAN) {
                    // BAN
                    PontisAPI.getPontisAPI().getCloudPlayerManager().playerExecutor(this.uuid).kick(
                            Component.text("Pontis").color(ColorManager.MAIN_PONTIS).decorate(TextDecoration.BOLD)
                                    .append(Component.newline())
                                    .append(Component.newline())
                                    .append(Component.text("You are currently banned from the server").color(ColorManager.LIGHT_RED))
                                    .append(Component.newline())
                                    .append(Component.newline())
                                    .append(Component.text("Reason: ").color(ColorManager.GRAY))
                                    .append(Component.text(this.reason).color(ColorManager.WHITE))
                                    .append(Component.newline())
                                    .append(Component.text("Duration: ").color(ColorManager.GRAY))
                                    .append(Component.text(this.calculateDuration()).color(ColorManager.WHITE))
                                    .append(Component.newline())
                                    .append(Component.newline())
                                    .append(Component.text("Unfair? Appeal in our Discord:").color(ColorManager.SECONDARY_PONTIS))
                                    .append(Component.newline())
                                    .append(Component.text("discord.pontis.gg").color(ColorManager.BLUE))
                    );
                }
            }
        });
    }

    public Document toDocument() {
        Document doc = new Document();
        if (this.id != null)
            doc.put("_id", this.id);

        doc.put("uuid", this.uuid.toString());
        doc.put("username", this.username);
        doc.put("type", this.type.toString());
        doc.put("reason", this.reason);
        doc.put("startDate", this.startDate);
        doc.put("expiryDate", this.expiryDate);
        doc.put("endDate", this.endDate);
        doc.put("active", this.active);

        Document punisherDocument = new Document();
        punisherDocument.put("uuid", this.punisherUUID.toString());
        punisherDocument.put("username", this.punisherName);

        doc.put("punisher", punisherDocument);

        return doc;
    }

    public Punishment fromDocument(Document doc) {
        this.id = doc.getObjectId("_id");

        this.setUuid(UUID.fromString(doc.getString("uuid")));
        this.setUsername(doc.getString("name"));
        this.setType(PunishmentType.valueOf(doc.getString("type")));
        this.setReason(doc.getString("reason"));
        this.setStartDate(doc.getDate("startDate"));
        this.setExpiryDate(doc.getDate("expiryDate"));
        this.setEndDate(doc.getDate("endDate"));
        this.setActive(doc.getBoolean("active"));

        Document punisherDocument = (Document) doc.get("punisher");
        this.setPunisherUUID(UUID.fromString(punisherDocument.getString("uuid")));
        this.setPunisherName(punisherDocument.getString("name"));

        return this;
    }

    public String calculateDuration() {
        // Convert Dates to LocalDateTime
        LocalDateTime start = convertToLocalDateTime(startDate);
        LocalDateTime expiry = convertToLocalDateTime(expiryDate);

        // Calculate Period for years, months and days
        Period period = Period.between(start.toLocalDate(), expiry.toLocalDate());
        // Calculate Duration for hours, minutes, and seconds
        Duration duration = Duration.between(start, expiry);

        // Subtract the days from the duration to avoid counting them twice
        duration = duration.minus(period.getDays(), ChronoUnit.DAYS);

        long years = period.getYears();
        long months = period.getMonths();
        long days = period.getDays();
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        long seconds = duration.getSeconds() % 60;

        StringBuilder result = new StringBuilder();

        if (years > 0) result.append(years).append(" years, ");
        if (months > 0) result.append(months).append(" months, ");
        if (days > 0) result.append(days).append(" days, ");
        if (hours > 0) result.append(hours).append(" hours, ");
        if (minutes > 0) result.append(minutes).append(" minutes, ");
        if (seconds > 0) result.append(seconds).append(" seconds, ");

        // Remove last comma and space
        if (result.length() > 0) {
            result.setLength(result.length() - 2);
        }

        // Replace the last comma with " and " if there's more than one part
        int lastCommaIndex = result.lastIndexOf(", ");
        if (lastCommaIndex != -1) {
            result.replace(lastCommaIndex, lastCommaIndex + 2, " and ");
        }

        return result.toString();
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

}
