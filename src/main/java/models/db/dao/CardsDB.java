package models.db.dao;

import models.db.Database;
import models.db.interfaces.CardsDBInterface;
import models.dto.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CardsDB implements CardsDBInterface {
    Database db;

    public CardsDB(Database db) {
        this.db = db;
    }

    /**
     * add the card on the database
     *
     * @param frontType an integer representing the type of question
     * @param backType  (the type of answer(pictures, text, video,...)
     * @param packId    the id of the pack that the card belongs
     * @param point     the point that you get for answering the question correctly
     * @param front     the question
     * @param back      the response
     * @return id of inserted card
     */
    public int addCard(int frontType, int backType, int packId, int point, String front, String back) throws SQLException, ClassNotFoundException {
        // Connect
        try (Connection c = db.createConnection();
             PreparedStatement s = c.prepareStatement("INSERT INTO Cards (front, frontType, back, backType, lPoint, packId) VALUES (?, ?, ?, ?, ?, ?)")) {

            // Add values to statement
            s.setString(1, front);
            s.setString(2, String.valueOf(frontType));
            s.setString(3, back);
            s.setString(4, String.valueOf(backType));
            s.setString(5, String.valueOf(point));
            s.setString(6, String.valueOf(packId));

            s.execute();

            // Return inserted id
            ResultSet rs = s.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }

            return -1;
        }
    }

    /**
     * Get a cards that belongs to a pack determined by its packId
     *
     * @param packId
     */
    public ArrayList<Card> getCards(int packId) throws SQLException, ClassNotFoundException {
        ArrayList<Card> cards = new ArrayList<Card>();

        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("SELECT * FROM Cards WHERE packId = " + packId + ";");
             ResultSet rs = st.executeQuery()) {

            while (rs.next()) {
                String front = rs.getString("front");
                int backType = rs.getInt("backType");
                int frontType = rs.getInt("frontType");
                String back = rs.getString("back");
                int point = rs.getInt("lPoint");
                int id = rs.getInt("id");
                switch (backType) {
                    case 0 -> {
                            if(frontType == CardType.TEXT.getValue()){
                                cards.add(new Card(id, 0, 0, packId, point, front, back));
                            }
                            if(frontType==CardType.MEDIA_CARD.getValue()) {
                                MediaDB mediaDB = new MediaDB(db);
                                ArrayList<String> mediaFile = mediaDB.getMediaFile(id);
                                cards.add(new MediaCard(id, packId, point, front, back, mediaFile.get(0),mediaFile.get(1)));
                            }
                    }
                    case 1 -> {
                        ChoicesDB choicesDB = new ChoicesDB(db);
                        ArrayList<Choice> choices = choicesDB.getChoices(id);
                        cards.add(new MultipleChoiceCard(id, packId, point, front, back, choices));
                    }
                }
            }

            return cards;
        }
    }

    /**
     * Delete a card in the database
     *
     * @param id the id of the card
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public boolean deleteCard(int id) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("DELETE FROM Cards WHERE id = ?")) {

            st.setInt(1, id);
            int rowsUpdated = st.executeUpdate();
            return rowsUpdated == 1;
        }
    }

    /**
     * Update the details of a card in the database
     *
     * @param id        the id of the card
     * @param frontType the type of the question
     * @param backType  the type of the answer
     * @param packId    the id of the pack
     * @param lPoint    the points
     * @param front     the question
     * @param back      the answer
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public boolean updateCard(int id, int frontType, int backType, int packId, int lPoint, String front, String back) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("UPDATE Cards SET front = ?, frontType = ?, back = ?, backType = ?, lPoint = ?, packId = ? WHERE id = " + id)) {

            st.setString(1, front);
            st.setString(2, String.valueOf(frontType));
            st.setString(3, back);
            st.setString(4, String.valueOf(backType));
            st.setString(5, String.valueOf(lPoint));
            st.setString(6, String.valueOf(packId));

            int rowsUpdated = st.executeUpdate();

            // If there is 1 row that has been updated
            return rowsUpdated == 1;
        }
    }

    /**
     * Get the knowledge point (l_point in database) of a card from a user and a specific packet's card
     *
     * @param userId   User id
     * @param packetId Packet id of the card_id
     * @param cardId   Card id
     * @return The knowledge point of the user.
     */
    public int getKnowledgeCard(int userId, int packetId, int cardId) throws SQLException, ClassNotFoundException {
        try (Connection connection = db.createConnection();
             PreparedStatement st = connection.prepareStatement("SELECT lPoint FROM Cards WHERE packId IN (SELECT id FROM Packs WHERE userId = ? AND id = ?) AND id = ?")) {
            st.setString(1, String.valueOf(userId));
            st.setString(2, String.valueOf(packetId));
            st.setString(3, String.valueOf(cardId));
            try (ResultSet rs = st.executeQuery()) {
                rs.next();
                return rs.getInt("lPoint");
            }
        }
    }

    /**
     * Update the knowledge point (lPoint in database) of a card from a user and a specific packet's card
     *
     * @param userId          User id
     * @param packetId        Packet id of the cardId
     * @param cardId          Card id
     * @param knowledgePoints New lPoint value
     */
    @Override
    public void setCardKnowledge(int userId, int packetId, int cardId, int knowledgePoints) throws SQLException, ClassNotFoundException {
        try (Connection connection = db.createConnection();
             PreparedStatement st = connection.prepareStatement("UPDATE Cards SET lPoint = ? WHERE packId IN (SELECT id FROM Packs WHERE userId = ? AND id = ?) AND id = ?;")) {

            st.setString(1, String.valueOf(knowledgePoints));
            st.setString(2, String.valueOf(userId));
            st.setString(3, String.valueOf(packetId));
            st.setString(4, String.valueOf(cardId));

            int rowsUpdated = st.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException("No rows updated");
            }
        }
    }

    public interface PackTypesDBInterface {
        PackType addPackType(String type) throws SQLException, ClassNotFoundException;

        ArrayList<PackType> getPackTypes() throws SQLException, ClassNotFoundException;
    }
}
