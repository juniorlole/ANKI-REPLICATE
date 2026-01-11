package models.dto;

/**
 * Type of cards mapped to int.
 */
public enum CardType {
    TEXT(0),
    MULTIPLE_CHOICE(1),
    MEDIA_CARD(2);

    private final int value;

    CardType(int value) {
        this.value = value;
    }

    /**
     * To get the int representation of a card type
     * Useful when writing to the Database.
     */
    public int getValue() {
        return value;
    }

    /**
     * To get the CardType by int.
     * Useful when creating a card from the Database.
     */
    public static CardType fromValue(int value) {
        for (CardType type : CardType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        // Default value should never be reached
        return CardType.TEXT;
    }
}
