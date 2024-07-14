package net.pontiscraft.Core.events;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.PlayerProfile;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlayerDeathEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final Player attacker;
    private final Player victim;
    private final PlayerProfile victimProfile;
    private PlayerProfile attackerProfile;
    public PlayerDeathEvent(Player attacker, Player victim) {
        this.attacker = attacker;
        this.victim = victim;
        PontisAPI api = PontisAPI.getPontisAPI();
        this.victimProfile = api.getProfileManager().getProfile(victim).getPlayerProfile();

        this.attackerProfile = null;
        if (attacker != null)
            this.attackerProfile = api.getProfileManager().getProfile(attacker).getPlayerProfile();
    }

    public void broadcast() {
        if (attacker != null)
            Bukkit.broadcast(victim.displayName().color(victimProfile.getDisplayNameRankColor()).append(Component.text(" was killed by ").color(ColorManager.YELLOW)).append(attacker.displayName().color(attackerProfile.getDisplayNameRankColor())));
        else
            Bukkit.broadcast(victim.displayName().color(victimProfile.getDisplayNameRankColor()).append(Component.text(" died.").color(ColorManager.YELLOW)));
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlers;
    }
}
