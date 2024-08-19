package net.pontiscraft.Core.database;

import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.mongodb.reactivestreams.client.MongoDatabase;
import lombok.Getter;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.staff.punishments.Punishment;
import net.pontiscraft.Core.staff.punishments.PunishmentTrack;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class DatabaseManager {

    @Getter private final MongoClient mongoClient;

    public DatabaseManager(PontisCore main) {
        String connectionString = main.getCoreConfig().getString("connection-string");
        if (connectionString == null) {
            main.getServer().getPluginManager().disablePlugin(main);
            this.mongoClient = null;
            return;
        }

        this.mongoClient = MongoClients.create(connectionString);
    }

    public MongoDatabase getPlayerDatabase() {
        return this.mongoClient.getDatabase("player");
    }

    public MongoCollection<Document> getProfilesCollection() {
        return getPlayerDatabase().getCollection("player_profiles");
    }

    public MongoCollection<Document> getPunishmentsCollection() {
        return getPlayerDatabase().getCollection("player_punishments");
    }

    public void insertDocument(MongoCollection<Document> collection, Document doc) {
        DefaultSubscriber<InsertOneResult> insertSubscriber = new DefaultSubscriber<>(1);
        collection.insertOne(doc).subscribe(insertSubscriber);
    }

    public void updateDocument(MongoCollection<Document> collection, Document newDoc, Document filter, Consumer<UpdateResult> callback) {
        DefaultSubscriber<UpdateResult> updateSubscriber = new DefaultSubscriber<>(1);

        updateSubscriber.executeOnNext(updateResult -> {
            callback.accept((UpdateResult) updateResult);
        });

        updateSubscriber.executeOnError(throwable -> {
            throwable.printStackTrace(); // Log the stacktrace if an error occurs
            callback.accept(null);
        });

        collection.updateOne(filter, new Document("$set", newDoc)).subscribe(updateSubscriber);
    }

    public void getDocuments(MongoCollection<Document> collection, Document filter, Consumer<List<Document>> callback) {
        DefaultSubscriber<Document> sub = new DefaultSubscriber<>(Integer.MAX_VALUE);

        List<Document> documents = new ArrayList<>();

        sub.executeOnNext(documents::add);

        sub.executeOnComplete(() -> {
            callback.accept(Collections.unmodifiableList(documents));
        });

        sub.executeOnError(throwable -> {
            throwable.printStackTrace(); // Log the stacktrace if an error occurs
            callback.accept(Collections.emptyList());
        });

        collection.find(filter).subscribe(sub);
    }

    public void getDocument(MongoCollection<Document> collection, Document filter, Consumer<Document> callback) {
        getDocuments(collection, filter, documents -> {
            if (documents != null && !documents.isEmpty()) {
                callback.accept(documents.get(0));
            } else {
                callback.accept(null);
            }
        });
    }

    public void getPlayerProfileDocument(Player player, Consumer<Document> callback) {
        getPlayerProfileDocument(player.getUniqueId(), callback);
    }

    public void getPlayerProfileDocument(UUID uuid, Consumer<Document> callback) {
        getDocument(getProfilesCollection(), new Document("uuid", uuid.toString()), callback);
    }

    public void storePlayerProfileDocument(Player player, Document profileDocument, Consumer<Boolean> callback) {
        MongoCollection<Document> collection = getProfilesCollection();

        Document filter = new Document("uuid", player.getUniqueId().toString());

        updateDocument(collection, profileDocument, filter, updateResult -> {
            long matchedCount = updateResult.getMatchedCount();
            if (matchedCount > 0) {
                callback.accept(true); // Profiel bijgewerkt
            } else {
                insertDocument(collection, profileDocument);
                callback.accept(true); // Nieuw profiel toegevoegd
            }
        });
    }

    public void getActiveBanDocument(UUID uuid, Consumer<Document> callback) {
        getActivePunishmentDocument(uuid, "BAN", callback);
    }

    public void getActiveMuteDocument(UUID uuid, Consumer<Document> callback) {
        getActivePunishmentDocument(uuid, "MUTE", callback);
    }

    public void getActiveWarnDocument(UUID uuid, Consumer<Document> callback) {
        getActivePunishmentDocument(uuid, "WARN", callback);
    }

    public void getPunishmentDocuments(UUID uuid, Consumer<List<Document>> callback) {
        getDocuments(getPunishmentsCollection(), new Document("uuid", uuid.toString()), callback);
    }

    public void getActivePunishmentDocument(UUID uuid, String type, Consumer<Document> callback) {
        Document filter = new Document("uuid", uuid.toString())
                .append("active", true)
                .append("type", type)
                .append("$or", Arrays.asList(
                        new Document("expiryDate", new Document("$gt", new Date())), // expiryDate > huidige datum
                        new Document("expiryDate", new Document("$lt", "$startDate")) // expiryDate < startDate
                ));

        getDocuments(getPunishmentsCollection(), filter, (docs) -> {
            if (docs.isEmpty()) {
                callback.accept(null);
                return;
            }

            Document selected = docs.get(0);
            for (Document doc : docs) {
                if (doc.getDate("startDate").after(selected.getDate("startDate"))) {
                    selected = doc;
                }
            }

            callback.accept(selected);
        });
    }


    public void getTotalPunishmentsOfTrack(UUID uuid, PunishmentTrack track, Consumer<Integer> callback) {
        Document filter = new Document("uuid", uuid.toString())
                .append("track", track.toString());

        getDocuments(getPunishmentsCollection(), filter, (docs) -> {
            callback.accept(docs.size());
        });
    }

    public void storePunishmentDocument(Punishment punishment, Document punishmentDocument, Consumer<Boolean> callback) {
        MongoCollection<Document> collection = getPunishmentsCollection();

        Document filter = new Document("_id", punishment.getId());

        updateDocument(collection, punishmentDocument, filter, updateResult -> {
            long matchedCount = updateResult.getMatchedCount();
            if (matchedCount > 0) {
                callback.accept(true); // Profiel bijgewerkt
            } else {
                insertDocument(collection, punishmentDocument);
                callback.accept(true); // Nieuw profiel toegevoegd
            }
        });
    }
}
