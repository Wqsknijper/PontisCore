package net.pontiscraft.Core.listeners;

import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.GameProfile;
import net.pontiscraft.Core.events.PlayerDeathEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class PlayerDeathListener implements Listener {

    private final PontisAPI api;
    public PlayerDeathListener(PontisAPI api) {
        this.api = api;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        GameProfile victimProfile = api.getProfileManager().getProfile(e.getVictim()).getGameProfile();
        victimProfile.addDeath();
        victimProfile.setInGame(false);

        if (!e.getVictim().isOnline()) return;

        api.getGameManager().teleportToLobby(e.getVictim());

        if (e.getAttacker() == null) return;

        e.broadcast();

        GameProfile attackerProfile = api.getProfileManager().getProfile(e.getAttacker()).getGameProfile();
        attackerProfile.addKill();
    }

}
