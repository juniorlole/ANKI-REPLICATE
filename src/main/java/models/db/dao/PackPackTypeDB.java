package models.db.dao;

import models.db.Database;
import models.db.interfaces.PackPackTypeDBInterface;
import models.dto.PackType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PackPackTypeDB implements PackPackTypeDBInterface {
    Database db;

    public PackPackTypeDB(Database db) {
        this.db = db;
    }

    /**
     * TODO: implement this method (or similar one) and write a test for it
     * given a pack id and a packType id, add the packType to the pack
     * by creating the corresponding row in the PackPackType table
     *
     * @param packId
     * @param typeId
     */
    public void addPackTypeToPack(int packId, int typeId) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement s2 = c.prepareStatement("INSERT INTO PackPackType (packId, packTypeId) VALUES (?, ?)")) {

            s2.setString(1, String.valueOf(packId));
            s2.setString(2, String.valueOf(typeId));
            s2.execute();
        }
    }

    /**
     * TODO: write a test for this method
     * get the packType(s) of a pack
     *
     * @param packId
     * @return
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public ArrayList<PackType> getPackTypes(int packId) throws SQLException, ClassNotFoundException {
        ArrayList<PackType> packTypes = new ArrayList<>();
        String sqlStatement = "" +
                "SELECT PackTypes.id, PackTypes.name " +
                "FROM PackTypes " +
                "INNER JOIN PackPackType " +
                "ON PackTypes.id = PackPackType.packTypeId " +
                "WHERE PackPackType.packId = " + packId + ";";

        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement(sqlStatement);
             ResultSet rs = st.executeQuery()) {

            while (rs.next()) {
                int typeId = rs.getInt("id");
                String typeName = rs.getString("name");
                packTypes.add(new PackType(typeId, typeName));
            }

            return packTypes;
        }
    }
}
