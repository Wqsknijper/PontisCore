package net.pontiscraft.Core.listeners;

import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.data.GameProfile;
import net.pontiscraft.Core.server.ServerSettings;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class PlayerDamageListener implements Listener {

    private final PontisCore core;
    private final NPCRegistry registry;
    public PlayerDamageListener(PontisCore core) {
        this.core = core;
        this.registry = CitizensAPI.getNPCRegistry();
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (core.getPontisAPI().getServerManager().getServerSettings().serverType() != ServerSettings.ServerType.GAME) return;

        if (!(e.getEntity() instanceof Player) || registry.isNPC(e.getEntity())) return;

        GameProfile victimProfile = core.getPontisAPI().getProfileManager().getProfile(((Player) e.getEntity())).getGameProfile();
        if (!victimProfile.isInGame()) {
            e.setCancelled(true);
        }

        if (e.getCause() == EntityDamageEvent.DamageCause.FALL && !core.getPontisAPI().getGameManager().getGameSettings().isFallDamageSetting()) {
            e.setCancelled(true);
        } else if (!core.getPontisAPI().getGameManager().getServerSettings().playerTakesDamageSetting()) {
            e.setCancelled(true);
        } else
            e.setDamage(e.getDamage() * core.getPontisAPI().getGameManager().getGameSettings().getPlayerDamageMultiplier());

        if (e.getDamageSource().getCausingEntity() == null) return;

        if (e.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK && !e.isCancelled()) {
            Player attacker = (Player) e.getDamageSource().getCausingEntity();
            victimProfile.updateCombat(attacker);

            GameProfile attackerProfile = core.getPontisAPI().getProfileManager().getProfile(attacker).getGameProfile();
            attackerProfile.updateCombat(victimProfile.getParent().getPlayer());
        }
    }

}
