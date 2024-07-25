package net.pontiscraft.Core.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.GameProfile;
import net.pontiscraft.Core.events.PlayerDeathEvent;
import net.pontiscraft.Core.utils.ColorManager;
import org.bukkit.Bukkit;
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

        int victimKillstreak = victimProfile.getCurrentKillstreak();

        victimProfile.addDeath();
        victimProfile.setInGame(false);

        if (!e.getVictim().isOnline()) return;

        api.getGameManager().teleportToLobby(e.getVictim());

        if (e.getAttacker() == null) return;

        e.broadcast();

        GameProfile attackerProfile = api.getProfileManager().getProfile(e.getAttacker()).getGameProfile();
        if (victimKillstreak > 10) {
            Bukkit.broadcast(
                    Component.newline()
                            .append(Component.text(e.getAttacker().getName()).color(attackerProfile.getParent().getPlayerProfile().getDisplayNameRankColor()))
                            .append(Component.text(" has ended ").color(ColorManager.LIGHT_RED))
                            .append(Component.text(e.getVictim().getName()).color(victimProfile.getParent().getPlayerProfile().getDisplayNameRankColor()))
                            .append(Component.text("'s killstreak of ").color(ColorManager.LIGHT_RED))
                            .append(Component.text(victimKillstreak).color(ColorManager.YELLOW).decorate(TextDecoration.BOLD))
                            .append(Component.newline())
            );

            attackerProfile.getParent().getEconomyProfile().addCoins(5);
            e.getAttacker().sendMessage(Component.text("You got 5 coins for ending a high killstreak.").color(ColorManager.ORANGE));
        }

        attackerProfile.addKill();
    }

}
