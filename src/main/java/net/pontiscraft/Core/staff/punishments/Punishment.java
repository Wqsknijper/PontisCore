    package net.pontiscraft.Core.staff.punishments;

    import eu.cloudnetservice.driver.channel.ChannelMessage;
    import eu.cloudnetservice.driver.network.buffer.DataBuf;
    import lombok.Getter;
    import lombok.Setter;
    import net.kyori.adventure.text.Component;
    import net.kyori.adventure.text.format.TextDecoration;
    import net.pontiscraft.Core.PontisAPI;
    import net.pontiscraft.Core.data.PlayerProfile;
    import net.pontiscraft.Core.utils.ColorManager;
    import net.pontiscraft.Core.utils.GeneralUtil;
    import org.bson.Document;
    import org.bson.types.ObjectId;
    import org.bukkit.Bukkit;
    import org.bukkit.OfflinePlayer;
    import org.bukkit.entity.Player;

    import java.time.*;
    import java.time.temporal.ChronoUnit;
    import java.time.temporal.TemporalAccessor;
    import java.util.Date;
    import java.util.UUID;

    public class Punishment {

        @Getter ObjectId id;
        @Setter @Getter UUID uuid;
        @Setter @Getter String ip;
        @Setter @Getter String username;

        @Setter @Getter String reason;
        @Setter @Getter Date startDate;
        @Setter @Getter Date endDate;
        @Setter @Getter Date expiryDate;
        @Setter @Getter Boolean active;
        @Setter @Getter PunishmentType type;
        @Setter @Getter PunishmentTrack followedTrack;

        @Setter @Getter UUID punisherUUID;
        @Setter @Getter String punisherName;

        private Punishment() {

        }

        public Punishment(UUID uuid) {
            this.uuid = uuid;
            this.username = "unknown";
        }

        public Punishment(Player player) {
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
                        profile.setMute(this);
                    } else {
                        this.showPunishment();
                    }
                }

                ChannelMessage.builder()
                        .channel("pontiscore")
                        .message("staff_punishment_update")
                        .buffer(DataBuf.empty().writeUniqueId(this.uuid).writeString(this.type.toString()))
                        .targetAll()
                        .build()
                        .send();
            });
        }

        public boolean isActive() {
            if (!this.getActive()) return false;
            if (this.getExpiryDate().before(this.getStartDate())) return true;

            return this.getExpiryDate().after(Date.from(Instant.now()));
        }

        public void showPunishment() {
            if (this.type == PunishmentType.BAN)
                PontisAPI.getPontisAPI().getCloudPlayerManager().playerExecutor(this.uuid).kick(
                        Component.empty().append(Component.text("Pontis").color(ColorManager.MAIN_PONTIS).decorate(TextDecoration.BOLD))
                                .append(Component.newline())
                                .append(Component.newline())
                                .append(Component.text("You are currently banned from the server").color(ColorManager.LIGHT_RED))
                                .append(Component.newline())
                                .append(Component.newline())
                                .append(Component.text("Reason: ").color(ColorManager.GRAY))
                                .append(Component.text(this.reason).color(ColorManager.WHITE))
                                .append(Component.newline())
                                .append(Component.text("Duration: ").color(ColorManager.GRAY))
                                .append(Component.text(this.getTimeLeft()).color(ColorManager.WHITE))
                                .append(Component.newline())
                                .append(Component.newline())
                                .append(Component.text("Unfair? Appeal in our Discord:").color(ColorManager.SECONDARY_PONTIS))
                                .append(Component.newline())
                                .append(Component.text("discord.pontis.gg").color(ColorManager.BLUE))
                );

            else if (this.type == PunishmentType.MUTE)
                PontisAPI.getPontisAPI().getSpigotCore().getServer().getPlayer(this.uuid).sendMessage(
                        Component.empty()
                                .append(Component.text("You are currently muted!").color(ColorManager.LIGHT_RED))
                                .append(Component.newline())
                                .append(Component.text("Reason: ").color(ColorManager.GRAY))
                                .append(Component.text(this.getReason()).color(ColorManager.WHITE))
                                .append(Component.newline())
                                .append(Component.text("Duration: ").color(ColorManager.GRAY))
                                .append(Component.text(this.getTimeLeft()).color(ColorManager.WHITE))

                );
            else if (this.type == PunishmentType.WARN)
                PontisAPI.getPontisAPI().getSpigotCore().getServer().getPlayer(this.uuid).sendMessage(
                        Component.empty()
                                .append(Component.text("You are currently warned!").color(ColorManager.LIGHT_RED))
                                .append(Component.newline())
                                .append(Component.text("Reason: ").color(ColorManager.GRAY))
                                .append(Component.text(this.getReason()).color(ColorManager.WHITE))
                                .append(Component.newline())
                                .append(Component.text("Duration: ").color(ColorManager.GRAY))
                                .append(Component.text(this.getTimeLeft()).color(ColorManager.WHITE))

                );
        }

        public static Punishment getFromDocument(Document doc) {
            return new Punishment(UUID.fromString(doc.getString("uuid"))).fromDocument(doc);
        }

        public Document toDocument() {
            Document doc = new Document();
            if (this.id != null)
                doc.put("_id", this.id);

            doc.put("uuid", this.uuid.toString());
            doc.put("ip", this.ip);
            doc.put("username", this.username);
            doc.put("type", this.type.toString());
            doc.put("track", this.followedTrack.toString());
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
            try {
                this.id = doc.getObjectId("_id");
                this.uuid = UUID.fromString(doc.getString("uuid"));
                this.ip = (String) doc.getOrDefault("ip", "");
                this.username = doc.getString("username");
                this.type = PunishmentType.valueOf(doc.getString("type").toUpperCase());
                this.followedTrack = PunishmentTrack.valueOf(doc.getString("track"));
                this.reason = doc.getString("reason");
                this.startDate = doc.getDate("startDate");
                this.expiryDate = doc.getDate("expiryDate");
                this.endDate = doc.getDate("endDate");
                this.active = doc.getBoolean("active");

                Document punisherDocument = doc.get("punisher", Document.class);
                this.punisherUUID = UUID.fromString(punisherDocument.getString("uuid"));
                this.punisherName = punisherDocument.getString("username");

                return this;
            } catch (Exception e) {
                Bukkit.getLogger().info(e.getMessage());
                return null;
            }
        }

        public String getTimeLeft() {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiryDateTime = GeneralUtil.convertToLocalDateTime(this.expiryDate);
            return GeneralUtil.calculateDuration(now, expiryDateTime);
        }


        public String getDuration() {
            return GeneralUtil.calculateDuration(GeneralUtil.convertToLocalDateTime(this.startDate), GeneralUtil.convertToLocalDateTime(this.expiryDate));
        }

        public String getInitialDuration() {
            return GeneralUtil.calculateDuration(GeneralUtil.convertToLocalDateTime(this.startDate), GeneralUtil.convertToLocalDateTime(this.endDate));
        }

        public String getInitialTimeLeft() {
            return GeneralUtil.calculateDuration(LocalDateTime.now(), GeneralUtil.convertToLocalDateTime(this.endDate));
        }

    }
