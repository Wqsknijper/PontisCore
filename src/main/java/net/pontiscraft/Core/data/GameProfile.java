package net.pontiscraft.Core.data;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.server.LobbyItem;
import net.pontiscraft.Core.utils.ColorManager;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

import static net.pontiscraft.Core.utils.ListUtils.getContainingIndex;

public abstract class GameProfile implements DataProfile {

    @Getter private int kills;
    @Getter private int deaths;
    @Getter private int currentKillstreak;
    @Getter private int highestKillstreak;

    @Getter private String name;

    @Getter @Setter boolean inGame;
    @Getter private Player lastCombat;
    private BukkitTask combatTask;

    @Getter @Setter private LobbyItem[] playerLobbyItems = PontisAPI.getPontisAPI().getGameManager().getDefaultLobbyItems().clone();

    @Getter private final MainProfile parent;

    public GameProfile(MainProfile parent) {
        this.parent = parent;
        this.parent.setHasGameProfile(true);

        this.inGame = false;

        this.name = PontisAPI.getPontisAPI().getGameManager().getGameName();
    }

    public void updateCombat(Player player) {
        if (player != null) {
            if (this.lastCombat == null)
                this.parent.getPlayer().sendMessage(Component.text("You are now in combat").color(ColorManager.LIGHT_RED));

            this.lastCombat = player;

            updateCombatRunnable();
        } else {
            if (this.lastCombat != null)
                this.parent.getPlayer().sendMessage(Component.text("You are no longer in combat").color(ColorManager.GREEN));

            this.lastCombat = null;
        }
    }

    public void updateCombatRunnable() {
        if (this.combatTask != null)
            this.combatTask.cancel();

        this.combatTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (parent.getPlayer().isOnline())
                    updateCombat(null);
            }
        }.runTaskLater(PontisAPI.getPontisAPI().getSpigotCore(), PontisAPI.getPontisAPI().getGameManager().getGameSettings().getCombatTimer());
    }

    public boolean isInCombat() {
        return lastCombat != null;
    }

    public void addKill() {
        this.addKillstreak(1);
        this.addKills(1);
    }

    public void addKills(int kills) {
        this.kills += kills;
        this.parent.getEconomyProfile().addCoins(this.currentKillstreak / 5 + 1);
        this.updateKills();
    }

    public void addDeath() {
        this.addDeaths(1);
    }

    public void addDeaths(int deaths) {
        this.deaths += deaths;
        this.addKillstreak(this.currentKillstreak * -1);
        this.updateDeaths();
    }

    public void addKillstreak() {
        this.addKillstreak(1);
    }

    public void addKillstreak(int killstreak) {
        this.currentKillstreak += killstreak;
        if (currentKillstreak > highestKillstreak)
            this.addHighestKillstreak((int) (currentKillstreak - highestKillstreak));

        if (this.currentKillstreak % 5 == 0 && this.currentKillstreak != 0)
            Bukkit.broadcast(Component.newline().append(Component.text(parent.getPlayer().getName()).color(this.parent.getPlayerProfile().getDisplayNameRankColor()).append(Component.text(" is on a killstreak of ").color(ColorManager.GRAY).append(Component.text(this.currentKillstreak).color(ColorManager.GREEN).decorate(TextDecoration.BOLD)))).append(Component.newline()));

        this.updateKillstreak();
    }

    public void addHighestKillstreak() {
        this.addHighestKillstreak(1);
    }

    public void addHighestKillstreak(int highestKillstreak) {
        this.highestKillstreak += highestKillstreak;
        this.updateHighestKillstreak();
    }

    public abstract void updateStats();

    public void updateKills() {
        this.updateStats();
    }

    public void updateDeaths() {
        this.updateStats();
    }

    public void updateKillstreak() {
        this.updateStats();
    }

    public void updateHighestKillstreak() {
        this.updateStats();
    }

    public double getKD() {
        if (getKills() == 0 || getDeaths() == 0)
            return 0D;

        return Math.round(getKills() / (getDeaths() * 0.01D)) / 100D;
    }

    public void updateSlots() {
        Inventory inv = parent.getPlayer().getInventory();
        LobbyItem[] defaultLobbyItems = PontisAPI.getPontisAPI().getGameManager().getDefaultLobbyItems();

        playerLobbyItems = new LobbyItem[defaultLobbyItems.length];

        for (LobbyItem item : defaultLobbyItems) {
            if (item == null) continue;

            int index = getContainingIndex(inv.getContents(), item.item());
            if (index == -1 || index > playerLobbyItems.length) {
                playerLobbyItems = defaultLobbyItems.clone();
                return;
            }

            playerLobbyItems[index] = item;
        }
    }

    @Override
    public Document toDocument() {
        Document doc = new Document();

        doc.put("kills", this.kills);
        doc.put("deaths", this.deaths);

        doc.put("killstreak_current", this.currentKillstreak);
        doc.put("killstreak_highest", this.highestKillstreak);

        int index = 0;
        Document lobby_items = new Document();
        for (LobbyItem item : this.playerLobbyItems) {
            if (item != null) {
                lobby_items.put(String.valueOf(item.id()), index);
            }
            index++;
        }

        doc.put("lobby_items", lobby_items);

        return doc;
    }

    @Override
    public void fromDocument(Document document) {
        this.kills = document.getInteger("kills");
        this.deaths = document.getInteger("deaths");

        this.currentKillstreak = document.getInteger("killstreak_current");
        this.highestKillstreak = document.getInteger("killstreak_highest");

        Document lobby_items = (Document) document.getOrDefault("lobby_items", new Document());
        LobbyItem[] defaultLobbyItems = this.playerLobbyItems.clone();
        this.playerLobbyItems = new LobbyItem[defaultLobbyItems.length];

        int index = 0;
        for (LobbyItem item : defaultLobbyItems) {
            if (item != null) {
                if (lobby_items.containsKey(item.id()) && lobby_items.get(item.id()) instanceof Integer)
                    this.playerLobbyItems[lobby_items.getInteger(item.id())] = item;
                else {
                    this.playerLobbyItems = defaultLobbyItems.clone();
                    break;
                }
            }
            index++;
        }

        this.updateStats();
    }

    @Override
    public void createProfile(UUID uuid) {
        this.kills = 0;
        this.deaths = 0;
        this.currentKillstreak = 0;
        this.highestKillstreak = 0;

        this.updateStats();
    }
}
