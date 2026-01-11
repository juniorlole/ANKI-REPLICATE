package models.db.interfaces;

import models.dto.Choice;

import java.sql.SQLException;
import java.util.ArrayList;

public interface ChoicesDBInterface {

    void addChoices(int card_id, ArrayList<Choice> choices) throws SQLException, ClassNotFoundException;

    ArrayList<Choice> getChoices(int card_id) throws SQLException, ClassNotFoundException;

    void modifyChoice(int choice_id, boolean is_correct, String choice_text) throws SQLException, ClassNotFoundException;

    void deleteChoice(int choiceId) throws SQLException, ClassNotFoundException;
}
