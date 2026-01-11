package models.dto;

/**
 * Card contains as attribute the values of the database
 */
public class Card {
    private final int id;
    private final int packId;
    private final int point;
    CardType frontType, backType;
    private final String front;
    private final String back;

    public Card(int id, int frontType, int backType, int packId, int point, String front, String back) {
        this.id = id;
        this.frontType = CardType.fromValue(frontType);
        this.backType = CardType.fromValue(backType);
        this.packId = packId;
        this.front = front;
        this.back = back;
        this.point = point;
    }

    public int getId() {
        return id;
    }

    public CardType getFrontType() {
        return frontType;
    }

    public CardType getBackType() {
        return backType;
    }

    public int getPackId() {
        return packId;
    }

    public String getQuestion() {
        return front;
    }

    public String getResponse() {
        return back;
    }

    public int getPoint() {
        return point;
    }
}