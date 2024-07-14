package net.pontiscraft.Core.ranks;

import net.kyori.adventure.text.Component;
import net.luckperms.api.model.group.Group;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.data.MainProfile;
import net.pontiscraft.Core.data.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;

public class TablistManager {

    private final Player player;
    private final PontisCore core;
    private final PlayerProfile profile;
    public TablistManager(Player player, PontisCore core, PlayerProfile profile) {
        this.player = player;
        this.core = core;
        this.profile = profile;

        this.init();
    }

    public void init() {
        initTeam(player, player, profile);

        Component tabComponent = Component.empty();
        if (profile.hasPrefix())
            tabComponent = tabComponent.append(profile.getComponentPrefix()).append(Component.space());

        player.playerListName(tabComponent.append(profile.getDisplayNameComponent()));

        core.getServer().getOnlinePlayers().forEach(target -> {
            if (target == player) return;

            MainProfile targetProfile = core.getPontisAPI().getProfileManager().getProfile(target);
            initTeam(target, player, targetProfile.getPlayerProfile());
            initTeam(player, target, profile);
        });
    }

    public void initTeam(Player p, Player target, PlayerProfile pp) {
        Team targetTeam = getOrCreate(target, p.getUniqueId().toString(), getTeamWeight(pp.getLuckpermsUser().getPrimaryGroup()));
        targetTeam.addEntry(p.getName());
        targetTeam.color(pp.getDisplayNameRankColor());
        targetTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
    }

    public Team getOrCreate(Player t, String teamName, String weight) {
        teamName = weight + "-" + teamName;
        Team team = t.getScoreboard().getTeam(teamName);
        if (team == null) team = t.getScoreboard().registerNewTeam(teamName);

        return team;
    }

    public void end() {
        core.getServer().getOnlinePlayers().forEach(target -> getOrCreate(player, player.getUniqueId().toString(), getTeamWeight(profile.getLuckpermsUser().getPrimaryGroup())).unregister());
    }

    public String getTeamWeight(String primaryGroupName) {
        Group primaryGroup = core.getLuckPermsAPI().getGroupManager().getGroup(primaryGroupName);
        if (primaryGroup == null || primaryGroup.getWeight().isEmpty()) return "";

        int weight = primaryGroup.getWeight().getAsInt();
        weight = 100 - weight;

        return "" + (weight < 10 ? weight : Character.toString((char) (weight + 87)));
    }

}
