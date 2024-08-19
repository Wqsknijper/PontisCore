package net.pontiscraft.Core.data;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.server.ServerSettings;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Date;
import java.util.UUID;

public class MainProfile implements DataProfile {

    private Document names;
    private Document gameProfiles;

    @Getter @Setter private boolean hasGameProfile;

    @Getter private final PlayerProfile playerProfile;
    @Getter private final EconomyProfile economyProfile;
    @Getter @Setter private GameProfile gameProfile;

    private ObjectId id;
    @Getter private UUID uuid;
    @Getter private Player player;
    @Getter private Date creationDate;

    @Getter private String lastIP;

    @Getter private boolean loaded = false;
    public MainProfile(Player p) {
        this.player = p;

        this.playerProfile = new PlayerProfile(this);
        this.economyProfile = new EconomyProfile(this);

        this.gameProfiles = new Document();

        this.hasGameProfile = false;
    }

    @Override
    public Document toDocument() {
        Document doc = new Document();

        if (hasGameProfile) {
            gameProfiles.put(this.gameProfile.getName(), this.gameProfile.toDocument());
        }

        doc.put("uuid", uuid.toString());
        doc.put("last_ip", player.getAddress().toString());
        doc.put("names", this.names);
        doc.put("creation_date", this.creationDate);
        doc.put("economyprofile", this.economyProfile.toDocument());
        doc.put("gameprofiles", gameProfiles);

        return doc;
    }

    @Override
    public void fromDocument(Document document) {
        this.id = document.getObjectId("_id");
        this.uuid = UUID.fromString(document.getString("uuid"));
        this.names = (Document) document.get("names");
        this.creationDate = (Date) document.getOrDefault("creation_date", new Date());
        this.lastIP = (String) document.getOrDefault("last_ip", "0.0.0.0");

        if (!this.names.containsKey(this.player.getName()))
            this.names.put(this.player.getName(), new Date());

        this.economyProfile.fromDocument((Document) document.get("economyprofile"));

        Document gameProfiles = (Document) document.get("gameprofiles");
        if (gameProfiles != null) this.gameProfiles = gameProfiles;

        if (PontisAPI.getPontisAPI().getServerManager().getServerSettings().serverType() == ServerSettings.ServerType.GAME) {
            String gameName = PontisAPI.getPontisAPI().getGameManager().getGameName();
            if (gameProfiles.containsKey(gameName))
                this.gameProfile.fromDocument((Document) gameProfiles.get(gameName));
            else
                this.gameProfile.createProfile(player.getUniqueId());
        }

        this.gameProfiles = gameProfiles;

        this.loaded = true;
    }

    @Override
    public void createProfile(UUID uuid) {
        this.uuid = uuid;

        this.names = new Document();
        this.names.put(this.player.getName(), new Date());

        this.creationDate = new Date();

        this.economyProfile.createProfile(uuid);
        if (this.hasGameProfile)
            this.gameProfile.createProfile(uuid);

        this.loaded = true;
    }
}
