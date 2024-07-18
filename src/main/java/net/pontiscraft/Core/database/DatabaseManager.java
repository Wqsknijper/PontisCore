package net.pontiscraft.Core.database;

import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.mongodb.reactivestreams.client.MongoDatabase;
import lombok.Getter;
import net.pontiscraft.Core.PontisCore;
import net.pontiscraft.Core.data.MainProfile;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.function.Consumer;

public class DatabaseManager {

    @Getter
    private final MongoClient mongoClient;
    private final ProfileManager profileManager;

    public DatabaseManager(PontisCore main, ProfileManager profileManager) {
        this.profileManager = profileManager;

        String connectionString = main.getCoreConfig().getString("connection-string");
        if (connectionString == null) {
            main.getServer().getPluginManager().disablePlugin(main);
            this.mongoClient = null;
        } else {
            this.mongoClient = MongoClients.create(connectionString);
        }
    }

    public MongoDatabase getPlayerDatabase() {
        return this.mongoClient.getDatabase("player");
    }

    public MongoCollection<Document> getProfilesCollection() {
        return getPlayerDatabase().getCollection("player_profiles");
    }

    public void getTopFromDatabase(String profilePath, String statistic, int limit, DatabaseSorting sorting, Consumer<List<Document>> callback) {
        String statPath = profilePath + "." + statistic;

        List<Bson> pipeline = Arrays.asList(
                Aggregates.project(Projections.fields(
                        Projections.include("uuid", "names"),
                        Projections.computed("stat", "$" + statPath)
                )),
                Aggregates.sort(sorting == DatabaseSorting.DESCENDING ? Sorts.descending("stat") : Sorts.ascending("stat")),
                Aggregates.limit(limit)
        );

        System.out.println("Executing aggregation pipeline: " + pipeline);

        List<Document> documents = new ArrayList<>();
        DefaultSubscriber<Document> subscriber = new DefaultSubscriber<>(
                documents::add,
                throwable -> {
                    System.err.println("Error during aggregation: " + throwable.getMessage());
                    throwable.printStackTrace();
                    callback.accept(Collections.emptyList());
                },
                () -> {
                    System.out.println("Received documents from aggregation: " + documents);
                    List<Document> topDocuments = new ArrayList<>();

                    for (Document document : documents) {
                        String uuidString = document.getString("uuid");
                        UUID uuid = UUID.fromString(uuidString);

                        MainProfile profile = profileManager.getProfile(uuid);

                        if (profile != null && profile.isLoaded()) {
                            // Speler is online en geladen, gebruik toDocument van MainProfile
                            Document profileDoc = profile.toDocument();
                            profileDoc.put("stat", document.get("stat"));
                            profileDoc.put("recentName", profile.getPlayer().getName());

                            topDocuments.add(profileDoc);
                        } else {
                            // Speler is offline, voeg document toe aan de lijst
                            topDocuments.add(document);
                        }
                    }

                    System.out.println("Top documents: " + topDocuments);
                    callback.accept(topDocuments);
                }
        );

        getProfilesCollection().aggregate(pipeline).subscribe(subscriber);
    }

    public void getPlayerProfileDocument(Player player, Consumer<Document> callback) {
        System.out.println("Fetching profile document for player: " + player.getName());
        getDocument(getProfilesCollection(), new Document("uuid", player.getUniqueId().toString()), callback);
    }

    public void storePlayerProfileDocument(Player player, Document profileDocument, Consumer<Boolean> callback) {
        Document filter = new Document("uuid", player.getUniqueId().toString());

        System.out.println("Storing profile document for player: " + player.getName());
        updateDocument(getProfilesCollection(), profileDocument, filter, updateResult -> {
            if (updateResult != null && updateResult.getMatchedCount() > 0) {
                System.out.println("Profile updated for player: " + player.getName());
                callback.accept(true); // Profiel bijgewerkt
            } else {
                insertDocument(getProfilesCollection(), profileDocument, success -> {
                    System.out.println("Profile inserted for player: " + player.getName());
                    callback.accept(success);
                });
            }
        });
    }

    private void insertDocument(MongoCollection<Document> collection, Document doc, Consumer<Boolean> callback) {
        collection.insertOne(doc).subscribe(new DefaultSubscriber<>(
                result -> callback.accept(true),
                throwable -> {
                    throwable.printStackTrace();
                    callback.accept(false);
                },
                null
        ));
    }

    private void updateDocument(MongoCollection<Document> collection, Document newDoc, Document filter, Consumer<UpdateResult> callback) {
        collection.updateOne(filter, new Document("$set", newDoc)).subscribe(new DefaultSubscriber<>(
                callback::accept,
                throwable -> {
                    throwable.printStackTrace();
                    callback.accept(null);
                },
                null
        ));
    }

    private void getDocument(MongoCollection<Document> collection, Document filter, Consumer<Document> callback) {
        collection.find(filter).first().subscribe(new DefaultSubscriber<>(
                document -> {
                    System.out.println("Document received: " + document);
                    callback.accept(document);
                },
                throwable -> {
                    System.err.println("Error fetching document: " + throwable.getMessage());
                    throwable.printStackTrace();
                    callback.accept(null);
                },
                () -> {
                    System.out.println("Finished fetching document");
                }
        ));
    }
}
