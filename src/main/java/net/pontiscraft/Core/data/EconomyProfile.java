package net.pontiscraft.Core.data;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.pontiscraft.Core.utils.ColorManager;
import org.bson.Document;

import java.util.UUID;

public class EconomyProfile implements DataProfile {

    @Getter private long coins;
    @Getter private long experience;

    private final MainProfile parent;

    public EconomyProfile(MainProfile parent) {
        this.parent = parent;
    }

    public void addCoin() {
        this.addCoins(1);
    }

    public void takeCoin() {
        this.takeCoins(1);
    }

    public void addExperience() {
        this.addExperience(1);
    }

    public void takeExperience() {
        this.takeExperience(1);
    }

    public void addCoins(int coins) {
        this.coins += coins;
        parent.getPlayer().sendMessage(Component.text("+" + coins + " coin" + (coins == 1 ? "." : "s.")).color(ColorManager.ORANGE));
    }

    public void takeCoins(int coins) {
        this.coins -= coins;
    }

    public void addExperience(int experience) {
        this.experience += experience;
        parent.getPlayer().sendMessage(Component.text("+" + experience + " experience.").color(ColorManager.GREEN));
    }

    public void takeExperience(int experience) {
        this.experience -= experience;
    }

    @Override
    public Document toDocument() {
        Document doc = new Document();

        doc.put("coins", this.coins);
        doc.put("experience", this.experience);

        return doc;
    }

    @Override
    public void fromDocument(Document document) {
        this.coins = document.getLong("coins");
        this.experience = document.getLong("experience");
    }

    @Override
    public void createProfile(UUID uuid) {
        this.coins = 0;
        this.experience = 0;
    }
}
