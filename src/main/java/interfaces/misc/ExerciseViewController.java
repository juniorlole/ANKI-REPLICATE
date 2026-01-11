package interfaces.misc;

import models.dto.Card;
import models.dto.Choice;

import java.io.File;
import java.util.ArrayList;

public interface ExerciseViewController {
    void setListener(ExerciseController listener);

    void setDeckName(String deckName);

    void setNextTextQuestion(String question, int idx, int total);

    void setNextChoiceQuestion(String question, int idx, int total, ArrayList<Choice> choices);

    void setAnswer(Card card, boolean isLast);

    void showKnowledgeLevel(int points, KnowledgeLevel level);

    void setMedia(String filename, String extension);
}
