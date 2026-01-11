package models.db.dao;

import models.db.Database;
import models.db.interfaces.PacksDBInterface;
import models.dto.Card;
import models.dto.Pack;
import models.dto.PackType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PacksDB implements PacksDBInterface {
    Database db;

    public PacksDB(Database db) {
        this.db = db;
    }

    /**
     * create a new pack in the database
     * TODO: provide the other fields as well, like the category
     *
     * @param name
     * @param userId
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public int addPack(String name, int userId, ArrayList<PackType> packTypes) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement s = c.prepareStatement("INSERT INTO Packs (name, userId) VALUES (?, ?)")) {
            // Add values to statement
            s.setString(1, name);
            s.setString(2, String.valueOf(userId));
            s.execute();

            // Get the id of the pack we just added
            int packId;
            ResultSet generatedKeys = s.getGeneratedKeys();
            if (generatedKeys.next()) {
                packId = generatedKeys.getInt(1);
            } else {
                throw new SQLException("Creating pack failed, no ID obtained.");
            }

            // associate the types with the new pack
            for (PackType packType : packTypes) {
                PackPackTypeDB packPackTypeDB = new PackPackTypeDB(db);
                packPackTypeDB.addPackTypeToPack(packId, packType.getId());
            }

            return packId;
        }
    }

    /**
     * get the pack of cards determined by it's id with all the cards inside
     *
     * @param packId
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public Pack getPack(int packId) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("SELECT name FROM Packs WHERE id = ?;")) {

            st.setInt(1, packId);
            try (ResultSet rs = st.executeQuery()) {
                String name = rs.getString("name");
                CardsDB cardsDB = new CardsDB(db);
                ArrayList<Card> cards = cardsDB.getCards(packId);
                PackPackTypeDB packPackTypeDB = new PackPackTypeDB(db);
                ArrayList<PackType> packTypes = packPackTypeDB.getPackTypes(packId);

                return new Pack(packId, packTypes, name, cards);
            }
        }
    }

    /**
     * get all the packs belonging to a user identified with his user id and having the specified categories
     *
     * @param userId
     * @param categories
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public ArrayList<Pack> getPacks(int userId, ArrayList<PackType> categories) throws SQLException, ClassNotFoundException {
        ArrayList<Pack> packs = new ArrayList<Pack>();
        PreparedStatement st = null;

        try (Connection c = db.createConnection()) {
            if (categories == null || categories.size() == 0) {
                // Don't take into account the categories
                st = c.prepareStatement("SELECT id FROM Packs WHERE userId = ?;");
                st.setInt(1, userId);
            } else {
                // Take into account the categories

                // st.setArray is not supported by the JDBC driver used, so can't use prepared statement for the array of categories
                String categoryArray = "";
                for (int i = 0; i < categories.size(); i++) {
                    categoryArray += categories.get(i).getId();
                    if (i + 1 < categories.size()) categoryArray += ",";
                }

                st = c.prepareStatement(
                        "SELECT id FROM Packs " +
                                "WHERE userId = ? " +
                                "AND ( " +
                                "   SELECT COUNT(*) FROM PackPackType WHERE packId = id " +
                                ") = ? " +
                                "AND NOT EXISTS( " +
                                "   SELECT * FROM PackPackType WHERE packId = id AND packTypeId NOT IN (" + categoryArray + ") " +
                                ");"
                );

                st.setInt(1, userId);
                st.setInt(2, categories.size());
            }

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    Pack p = getPack(id);
                    packs.add(p);
                }

                return packs;
            }
        } finally {
            if (st != null) st.close();
        }
    }

    /**
     * get all the packs belonging to a user identified with his user id
     *
     * @param userId
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public ArrayList<Pack> getPacks(int userId) throws SQLException, ClassNotFoundException {
        return getPacks(userId, null);
    }

    /**
     * edit the pack name of a pack
     *
     * @param pack_id
     * @param name
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public void editPackName(int pack_id, String name) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("UPDATE Packs SET name = ? WHERE id = " + pack_id)) {

            st.setString(1, name);
            st.executeQuery().close();
        }
    }

    /**
     * Delete a pack from the database
     *
     * @param pack_id the id of the pack
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public boolean deletePack(int pack_id) throws SQLException, ClassNotFoundException {
        if (pack_id < 0)
            throw new IllegalArgumentException("pack id must be positive");

        // Connect
        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("delete FROM Packs WHERE id = ?")) {

            st.setInt(1, pack_id);
            int rowsUpdated = st.executeUpdate();

            return rowsUpdated == 1;
        }
    }
}
