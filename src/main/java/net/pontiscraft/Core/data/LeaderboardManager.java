package net.pontiscraft.Core.data;

import net.pontiscraft.Core.database.DatabaseManager;
import net.pontiscraft.Core.database.DatabaseSorting;
import net.pontiscraft.Core.database.ProfileManager;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class LeaderboardManager {
    private final DatabaseManager dbManager;
    private final ProfileManager profileManager;

    public LeaderboardManager(DatabaseManager dbManager, ProfileManager profileManager) {
        this.dbManager = dbManager;
        this.profileManager = profileManager;
    }

    public void getTopPlayers(String profilePath, String statistic, int limit, DatabaseSorting sorting, Consumer<List<String>> callback) {
//        dbManager.getTopFromDatabase(profilePath, statistic, limit, sorting, topPlayersFromDB -> {
//            List<PlayerStatEntry> combinedStats = new ArrayList<>();
//
//            for (MainProfile profile : profileManager.getAllProfiles()) {
//                Document playerDoc = new Document();
//                playerDoc.put("uuid", profile.getUuid().toString());
//                playerDoc.put("recentName", profile.getPlayer().getName());
//
//                int statValue = switch (statistic) {
//                    case "kills" -> profile.getGameProfile().getKills();
//                    case "coins" -> (int) profile.getEconomyProfile().getCoins();
//                    case "experience" -> (int) profile.getEconomyProfile().getExperience();
//                    default -> 0;
//                };
//                playerDoc.put("stat", statValue);
//                combinedStats.add(new PlayerStatEntry(playerDoc, statValue));
//            }
//
//            for (Document doc : topPlayersFromDB) {
//                combinedStats.add(new PlayerStatEntry(doc, doc.getInteger("stat")));
//            }
//
//            combinedStats.sort(sorting == DatabaseSorting.DESCENDING ?
//                    Comparator.comparingInt(PlayerStatEntry::getStatValue).reversed() :
//                    Comparator.comparingInt(PlayerStatEntry::getStatValue));
//
//            List<String> topPlayers = new ArrayList<>();
//            for (int i = 0; i < Math.min(limit, combinedStats.size()); i++) {
//                PlayerStatEntry entry = combinedStats.get(i);
//                Document playerDoc = entry.getPlayerDoc();
//                String recentName = playerDoc.getString("recentName");
//                int statValue = entry.getStatValue();
//                topPlayers.add("#" + (i + 1) + " " + recentName + " " + statValue);
//            }
//
//            callback.accept(topPlayers);
//        });
    }

    public void getTopBridgesKills(int limit, DatabaseSorting sorting, Consumer<List<String>> callback) {
        getTopPlayers("gameprofiles.bridges", "kills", limit, sorting, callback);
    }

    public void getTopEconomyCoins(int limit, DatabaseSorting sorting, Consumer<List<String>> callback) {
        getTopPlayers("economyprofile", "coins", limit, sorting, callback);
    }

    public void getTopEconomyExperience(int limit, DatabaseSorting sorting, Consumer<List<String>> callback) {
        getTopPlayers("economyprofile", "experience", limit, sorting, callback);
    }

    private static class PlayerStatEntry {
        private final Document playerDoc;
        private final int statValue;

        public PlayerStatEntry(Document playerDoc, int statValue) {
            this.playerDoc = playerDoc;
            this.statValue = statValue;
        }

        public Document getPlayerDoc() {
            return playerDoc;
        }

        public int getStatValue() {
            return statValue;
        }
    }
}

