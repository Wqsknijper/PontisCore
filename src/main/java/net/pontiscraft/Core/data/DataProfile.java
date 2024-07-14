package net.pontiscraft.Core.data;

import org.bson.Document;

import java.util.UUID;

public interface DataProfile {

    Document toDocument();
    void fromDocument(Document document);
    void createProfile(UUID uuid);

}
