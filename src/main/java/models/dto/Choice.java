package models.dto;

public class Choice {
    private final int cardId;
    private final String choiceText;
    private final boolean isCorrect;

    public Choice(int cardId, String choiceText, boolean isCorrect) {
        this.cardId = cardId;
        this.choiceText = choiceText;
        this.isCorrect = isCorrect;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public String getChoiceText() {
        return choiceText;
    }

    public int getCardId() {
        return cardId;
    }
}

