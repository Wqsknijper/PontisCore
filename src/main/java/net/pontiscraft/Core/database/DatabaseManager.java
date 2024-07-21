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
import org.bson.Document;
import org.bson.types.ObjectId;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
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
            throwable.printStackTrace();
            callback.accept(null);
        });

        collection.updateOne(filter, new Document("$set", newDoc)).subscribe(updateSubscriber);
    }

    public void getDocuments(MongoCollection<Document> collection, Document filter, Consumer<List<Document>> callback, int maxValues) {
        DefaultSubscriber<Document> sub = new DefaultSubscriber<>(maxValues);

        List<Document> documents = new ArrayList<>();

        sub.executeOnNext(doc -> {
            documents.add((Document) doc);
        });

        sub.executeOnComplete(() -> callback.accept(Collections.unmodifiableList(documents)));

        sub.executeOnError(throwable -> {
            throwable.printStackTrace();
            callback.accept(Collections.emptyList());
        });

        collection.find(filter).limit(maxValues).subscribe(sub);
    }

    public void getDocument(MongoCollection<Document> collection, Document filter, Consumer<Document> callback) {
        getDocuments(collection, filter, documents -> {
            if (documents != null && !documents.isEmpty()) {
                callback.accept(documents.get(0));
            } else {
                callback.accept(null);
            }
        }, 1);
    }

    public void getPlayerProfileDocument(Player player, Consumer<Document> callback) {
        getDocument(getProfilesCollection(), new Document("uuid", player.getUniqueId().toString()), callback);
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

    public void getActivePunishmentDocument(Player player, Consumer<Document> callback) {
        this.getActivePunishmentDocument(player.getUniqueId(), callback);
    }

    public void getActivePunishmentDocument(UUID player, Consumer<Document> callback) {
        getDocument(getPunishmentsCollection(), new Document("uuid", player.toString()).append("active", true), callback);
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