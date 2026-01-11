package models.db.dao;

import models.db.Database;
import models.db.interfaces.MediaDBInterface;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MediaDB implements MediaDBInterface {
    Database db;

    public MediaDB(Database db) {
        this.db = db;
    }

    /***
     * Adds a media file with its UUID, extension and links it to a card with id cardId
     * @param cardId    The id of the card the media file belongs to
     * @param UUID      The UUID of the media file (its new name)
     * @param extension The original extension of the media file
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public void addMediaFile(int cardId, String UUID, String extension) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("INSERT INTO Media VALUES (?, ?, ?);")) {

            st.setString(1, UUID);
            st.setString(2, extension);
            st.setInt(3, cardId);

            int rowsInserted = st.executeUpdate();
            if (rowsInserted != 1) {
                // The row wasn't inserted
                throw new SQLException("Failed to insert media file!");
            }
        }
    }

    /**
     * @param cardId
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public ArrayList<String> getMediaFile(int cardId) throws SQLException, ClassNotFoundException {
        ArrayList<String> s = new ArrayList<String>();
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("SELECT UUID,extension FROM Media WHERE cardId = ?;")) {

            st.setInt(1, cardId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    s.add(rs.getString("UUID"));
                    s.add(rs.getString("extension"));
                }
            }
        }
        return s;
    }
}
