package models.db.dao;

import models.db.Database;
import models.db.interfaces.ChoicesDBInterface;
import models.dto.Choice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ChoicesDB implements ChoicesDBInterface {
    Database db;

    public ChoicesDB(Database db) {
        this.db = db;
    }

    /**
     * Add choices for a multiple choice question in the database
     *
     * @param cardId  the id of the card
     * @param choices the choices
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public void addChoices(int cardId, ArrayList<Choice> choices) throws SQLException, ClassNotFoundException {
        // Connect
        try (Connection c = db.createConnection()) {
            for (Choice choice : choices) {
                try (PreparedStatement s = c.prepareStatement("INSERT INTO Choices (choiceText, isCorrect, cardId) VALUES (?, ?, ?)")) {
                    // Add values to statement
                    s.setString(1, choice.getChoiceText());
                    s.setBoolean(2, choice.isCorrect());
                    s.setInt(3, cardId);

                    int rowInserted = s.executeUpdate();

                    if (rowInserted != 1) {
                        throw new SQLException("Failed to insert choice \"" + choice.getChoiceText() + "\"");
                    }
                }
            }
        }
    }

    /**
     * Get all the choices of a multiple choice question
     *
     * @param cardId the id of the card
     * @return
     */
    @Override
    public ArrayList<Choice> getChoices(int cardId) throws SQLException, ClassNotFoundException {
        ArrayList<Choice> choices = new ArrayList<>();
        try (Connection connection = db.createConnection();
             PreparedStatement st = connection.prepareStatement("SELECT * FROM Choices WHERE cardId=?")) {

            st.setInt(1, cardId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String choiceText = rs.getString("choiceText");
                    boolean isCorrect = rs.getBoolean("isCorrect");
                    Choice choice = new Choice(id, choiceText, isCorrect);
                    choices.add(choice);
                }
                return choices;
            }
        }
    }

    /**
     * Modify a choice in the database
     *
     * @param choiceId   the id of the choice
     * @param isCorrect  true if it is the right answer of the question
     * @param choiceText the choice
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public void modifyChoice(int choiceId, boolean isCorrect, String choiceText) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("UPDATE Choices SET choiceText = ?, isCorrect = ? WHERE id = ?")) {

            st.setString(1, choiceText);
            st.setBoolean(2, isCorrect);
            st.setInt(3, choiceId);

            int rowsUpdated = st.executeUpdate();

            // If there is 1 row that has been updated
            if (rowsUpdated != 1) {
                // TODO: add test for this case
                throw new SQLException("The db has not been updated");
            }
        }
    }

    /**
     * Delete a choice in the database
     *
     * @param choiceId the id of the choice
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public void deleteChoice(int choiceId) throws SQLException, ClassNotFoundException {
        if (choiceId < 0)
            throw new IllegalArgumentException("choice id must be positive");

        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("DELETE FROM Choices WHERE id = ?")) {

            st.setInt(1, choiceId);

            int rowsUpdated = st.executeUpdate();

            if (rowsUpdated != 1) {
                // TODO: add test for this case
                throw new SQLException("The database has not been updated");
            }
        }
    }
}
