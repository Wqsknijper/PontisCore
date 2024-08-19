package net.pontiscraft.Core.staff.punishments;

import lombok.Getter;
import net.luckperms.api.track.Track;

import java.time.Duration;
import java.util.Optional;

@Getter
public enum PunishmentTrack {

    CHEATING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.IP_BAN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.IP_BAN, Duration.ofDays(30)),
            new TrackPunishment(PunishmentType.IP_BAN, Duration.ofDays(90)),
            new TrackPunishment(PunishmentType.IP_BAN, Duration.ofSeconds(-1))
    }, "Use of illegal modifications"),
    USERNAME(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.NAME, Duration.ofSeconds(-1))
    }, "Inappropriate Username"),
    SWEARING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(30)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(90)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofSeconds(-1))
    }, "Swearing"),
    HATE_SPEECH(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(3)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(30))
    }, "Hate speech"),
    BUG_ABUSING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.BAN, Duration.ofDays(3)),
            new TrackPunishment(PunishmentType.BAN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.BAN, Duration.ofDays(30)),
            new TrackPunishment(PunishmentType.BAN, Duration.ofSeconds(-1))
    }, "Abuse of bugs"),
    DISCRIMINATION(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(30)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofSeconds(-1))
    }, "Discrimination"),
    ADVERTISING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(3)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(30))
    }, "Advertising"),
    BULLYING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(30))
    }, "Bullying"),
    IMPERSONATING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(3)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14))
    }, "Impersonating"),
    SPAMMING(new TrackPunishment[]{
       new TrackPunishment(PunishmentType.WARN, Duration.ofDays(14)),
       new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(1)),
       new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(3)),
       new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7))
    }, "Spamming"),
    SUICIDE_ENCOURAGEMENT(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(3)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(30)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofSeconds(-1))
    }, "Suicide encouragement"),
    THREATENING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(3)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofDays(30)),
            new TrackPunishment(PunishmentType.MUTE, Duration.ofSeconds(-1))
    }, "Threatening"),
    MULTI_ACCOUNTING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.BAN, Duration.ofDays(7)),
            new TrackPunishment(PunishmentType.BAN, Duration.ofDays(14)),
            new TrackPunishment(PunishmentType.BAN, Duration.ofSeconds(-1))
    }, "Multi-accounting"),
    DOXING(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.IP_BAN, Duration.ofDays(30)),
            new TrackPunishment(PunishmentType.IP_BAN, Duration.ofSeconds(-1))
    }, "Doxing"),
    NETWORK_BAN(new TrackPunishment[]{
            new TrackPunishment(PunishmentType.IP_BAN, Duration.ofSeconds(-1))
    }, "Network ban");

    public TrackPunishment getNext(int a) {
        if (punishments.length > a) return this.punishments[a];
        return this.punishments[punishments.length - 1];
    }

    final TrackPunishment[] punishments;
    final String reason;
    PunishmentTrack(TrackPunishment[] punishments, String reason) {
        this.punishments = punishments;
        this.reason = reason;
    }

    public static Optional<PunishmentTrack> fromString(String categoryName) {
        try {
            return Optional.of(PunishmentTrack.valueOf(categoryName.toUpperCase()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

}
