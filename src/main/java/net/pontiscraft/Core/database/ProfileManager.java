package net.pontiscraft.Core.database;

import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.MainProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;

public class ProfileManager {

    private final HashMap<UUID, MainProfile> profileMap = new HashMap<>();

    private final PontisAPI api;
    public ProfileManager(PontisAPI api) {
        this.api = api;
    }

    public MainProfile getProfile(Player player) {
        return profileMap.get(player.getUniqueId());
    }

    public MainProfile getProfile(UUID uuid) {
        return profileMap.get(uuid);
    }

    public MainProfile createProfile(Player player) {
        return this.setProfile(player, new MainProfile(player));
    }

    public MainProfile setProfile(Player player, MainProfile profile) {
        this.profileMap.put(player.getUniqueId(), profile);
        return profile;
    }

    public void deleteProfile(Player player) {
        this.profileMap.remove(player.getUniqueId());
    }

    public Collection<MainProfile> getAllProfiles() {
        return profileMap.values();
    }

}
