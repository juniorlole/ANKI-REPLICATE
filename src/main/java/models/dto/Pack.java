package models.dto;

import java.util.ArrayList;

/**
 * Pack contains a category arraylist with which park is associated and a card arraylist
 */
public class Pack {
    private final int id;
    private final String name;
    private final ArrayList<PackType> categories;
    private final ArrayList<Card> cards;

    public Pack(int id, ArrayList<PackType> categories, String name, ArrayList<Card> cards) {
        this.id = id;
        this.categories = categories;
        this.name = name;
        this.cards = cards;
    }

    public int getId() {
        return id;
    }

    public ArrayList<PackType> getCategories() {
        return categories;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Card> getCards() {
        return cards;
    }
}

