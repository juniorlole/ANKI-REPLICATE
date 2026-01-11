package models.dto;

import java.util.ArrayList;

public class MultipleChoiceCard extends Card {
    private final ArrayList<Choice> choices;

    public MultipleChoiceCard(int id, int packId, int point, String front, String back, ArrayList<Choice> choices) {
        super(id, 1, 1, packId, point, front, back);
        this.choices = choices;
    }

    public ArrayList<Choice> getChoices() {
        return choices;
    }
}
