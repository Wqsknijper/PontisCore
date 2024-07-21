package net.pontiscraft.Core.game;

import lombok.Getter;
import lombok.Setter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.trait.SkinTrait;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.PontisAPI;
import net.pontiscraft.Core.data.GameProfile;
import net.pontiscraft.Core.database.ProfileManager;
import net.pontiscraft.Core.game.scoreboard.CustomScoreboardManager;
import net.pontiscraft.Core.server.LobbyItem;
import net.pontiscraft.Core.server.ServerManager;
import net.pontiscraft.Core.server.ServerSettings;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.*;

public abstract class GameManager extends ServerManager {

    @Getter private final HashMap<String, Location> configuratedSpawns = new HashMap<>();

    @Getter private final List<Location> gameSpawns = new ArrayList<>();

    @Getter private final GameSettings gameSettings;

    @Getter @Setter private Location lobby;

    @Getter @Setter private CustomScoreboardManager scoreboardManager;

    @Getter private final HashMap<String, NPC> npcs = new HashMap<>();

    private final Random random = new Random();

    @Getter @Setter private String gameName;

    public GameManager(JavaPlugin main, ProfileManager profileManager, String gameName) {
        super(main, profileManager);

        this.gameName = gameName;

        this.gameSettings = new GameSettings();

        this.getServerSettings().serverType(ServerSettings.ServerType.GAME);

        this.initiateSettings();
        this.initiateLobbyItems();


        this.loadSpawns();
        this.spawnNPCs();

        this.scoreboardManager = new CustomScoreboardManager(PontisAPI.getPontisAPI().getSpigotCore());

        World mainWorld = main.getServer().getWorld("world");
        if (mainWorld != null) {
            mainWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            mainWorld.setGameRule(GameRule.RANDOM_TICK_SPEED, 0);
            mainWorld.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            mainWorld.setGameRule(GameRule.LOG_ADMIN_COMMANDS, true);
            mainWorld.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            mainWorld.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        }

        if (gameSettings.isHasRandomSpawns())
            this.gameSpawns.addAll(generateRandomSpawns(this.configuratedSpawns.get("_center"), gameSettings.getRandomSpawnsRangeStart(), gameSettings.getRandomSpawnsRangeEnd(), gameSettings.getRandomSpawnsRangeAmount()));
    }

    public abstract void initiateSettings();

    private void spawnNPCs() {
        this.getConfig().getConfigurationSection("npcs").getKeys(false).forEach(id -> {
            ConfigurationSection section = this.getConfig().getConfigurationSection("npcs." + id);

            NPC npc = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, section.getString("name"));
            npc.setAlwaysUseNameHologram(true);
            npc.getOrAddTrait(SkinTrait.class).setSkinPersistent(section.getString("skinname"), section.getString("skinsignature"), section.getString("skintexture"));
            npc.spawn(section.getLocation("location"));

            this.npcs.put(id, npc);
        });

        this.boostAwayLoop();
    }

    private void loadSpawns() {
        this.getConfig().getConfigurationSection("spawns").getKeys(false).forEach(key -> this.configuratedSpawns.put(key, this.getConfig().getLocation("spawns." + key)));
    }

    public List<Location> generateRandomSpawns(Location center, int rangeStart, int rangeEnd, int amount) {
        Set<Location> uniqueSpawns = new HashSet<>();
        List<Location> rSpawns = new ArrayList<>();

        while (rSpawns.size() < amount) {
            double randomX = center.getX() + getRandomRange(rangeStart, rangeEnd);
            double randomY = center.getY();
            double randomZ = center.getZ() + getRandomRange(rangeStart, rangeEnd);

            Location randomLocation = new Location(center.getWorld(), randomX, randomY, randomZ);
            Location highestLoc = getHighestLocation(randomLocation);

            if (validateSpawnpoint(highestLoc) && uniqueSpawns.add(highestLoc)) {
                highestLoc.setDirection(highestLoc.toVector().subtract(center.toVector()).setY(0).multiply(-1));
                rSpawns.add(highestLoc);
            }
        }

        return rSpawns;
    }

    public Location getHighestLocation(Location location) {
        location.setY(location.getWorld().getMinHeight());
        while (!validateSpawnpoint(location) && gameSettings.getMaxSpawnHeight() > location.getY()) {
            location.setY(location.getY() + 1);
        }

        return location;
    }

    public boolean validateSpawnpoint(Location loc) {
        return loc.getBlock().getType() == Material.AIR &&
                loc.clone().add(0, 1, 0).getBlock().getType() == Material.AIR &&
                loc.clone().subtract(0, 1, 0).getBlock().getType() != Material.AIR &&
                loc.clone().subtract(0, 1, 0).getBlock().getType() != Material.VOID_AIR;
    }

    private int getRandomRange(int rangeStart, int rangeEnd) {
        if (rangeEnd <= rangeStart) {
            throw new IllegalArgumentException("rangeEnd must be greater than rangeStart");
        }

        int range = rangeEnd - rangeStart;
        return rangeStart + random.nextInt(range);
    }

    public Location getRandomSpawn() {
        final int range = getRandomRange(0, this.gameSpawns.size() - 1);
        Location loc = getHighestLocation(this.gameSpawns.get(range)).clone();
        if (validateSpawnpoint(loc))
            return loc.add(0.5, 0, 0.5);

        return getRandomSpawn();
    }

    public void boostAwayLoop() {
        getMain().getServer().getScheduler().runTaskTimer(getMain(), new Runnable() {
            @Override
            public void run() {
                getMain().getServer().getOnlinePlayers().forEach(p -> {
                    npcs.forEach((key, value) -> {
                        Location npcLoc = value.getStoredLocation();
                        Location pLoc = p.getLocation();
                        if (npcLoc.distance(pLoc) < 1)
                            p.setVelocity(new Vector(pLoc.getX() - npcLoc.getX(), pLoc.getY() - npcLoc.getY(), pLoc.getZ() - npcLoc.getZ()).normalize());
                    });
                });
            }
        }, 10, 2);
    }

    public abstract void spawn(Player player);

    @Override
    public void teleportToLobby(Player player) {
        super.teleportToLobby(player);

        GameProfile profile = getProfileManager().getProfile(player).getGameProfile();
        profile.setInGame(false);
        profile.updateCombat(null);

        int index = 0;
        for (LobbyItem item : profile.getPlayerLobbyItems()) {
            if (item == null)
                player.getInventory().setItem(index, new ItemStack(Material.AIR));
            else
                player.getInventory().setItem(index, item.item());

            index++;
        }
    }
}