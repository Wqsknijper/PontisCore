package net.pontiscraft.Core.data;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.luckperms.api.model.user.User;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.ranks.TablistManager;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentType;
import net.pontiscraft.Core.utils.ColorManager;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

public class PlayerProfile {

    @Getter private final User luckpermsUser;
    @Getter private final TablistManager tablistManager;

    @Setter @Getter private TextColor displayNameColor = ColorManager.GRAY;
    @Setter @Getter private NamedTextColor displayNameRankColor = NamedTextColor.GRAY;

    @Setter private String prefix = "";
    @Getter @Accessors(fluent = true) private Boolean hasPrefix = false;
    @Setter private String suffix = "";

    @Getter @Setter private Player lastMessaged;

    @Getter @Setter private Punishment warn;
    @Getter @Setter private Punishment mute;
    @Getter @Setter private boolean allowedToChat = false;

    private final MainProfile parent;

    public PlayerProfile(MainProfile p) {
        PontisAPI api = PontisAPI.getPontisAPI();

        this.parent = p;

        this.luckpermsUser = api.getSpigotCore().getLuckPermsAPI().getUserManager().getUser(parent.getPlayer().getUniqueId());

        if (this.luckpermsUser != null) {
            String tempPrefix = this.luckpermsUser.getCachedData().getMetaData().getPrefix();
            if (tempPrefix != null) {
                this.hasPrefix = true;
                this.prefix = tempPrefix;
            }

            String tempSuffix = this.luckpermsUser.getCachedData().getMetaData().getSuffix();
            if (tempSuffix != null) {
                this.suffix = tempSuffix;

                TextColor color = TextColor.fromHexString(suffix);
                if (color != null) {
                    this.displayNameRankColor = NamedTextColor.nearestTo(color);
                }

            }
        }

        this.tablistManager = new TablistManager(parent.getPlayer(), api.getSpigotCore(), this);

        this.checkPunishment(PunishmentType.MUTE);
        this.checkPunishment(PunishmentType.WARN);
    }

    public void checkPunishment(PunishmentType type) {
        PontisAPI.getPontisAPI().getDatabaseManager().getActivePunishmentDocument(parent.getPlayer().getUniqueId(), type.toString(), (doc) -> {
            if (doc != null) {
                Punishment pu = new Punishment(parent.getPlayer()).fromDocument(doc);
                switch (type) {
                    case BAN -> {
                        pu.showPunishment();
                    }
                    case MUTE -> {
                        this.allowedToChat = false;
                        this.mute = pu;
                    }
                    case WARN -> {
                        pu.showPunishment();
                        this.warn = pu;
                    }
                }
            } else if (type == PunishmentType.MUTE) this.allowedToChat = true;
        });
    }

    public Component getDisplayNameComponent() {
        return Component.text(parent.getPlayer().getName()).color(this.displayNameColor);
    }

    public String getDisplayNameString() {
        return "§" + displayNameColor.asHexString() + parent.getPlayer().getName();
    }

    public String getStringPrefix() {
        return prefix;
    }

    public Component getComponentPrefix() {
        return LegacyComponentSerializer.legacySection().deserialize(prefix);
    }
}
