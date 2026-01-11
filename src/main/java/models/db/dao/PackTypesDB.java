package models.db.dao;

import models.db.Database;
import models.dto.PackType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PackTypesDB implements CardsDB.PackTypesDBInterface {
    Database db;

    public PackTypesDB(Database db) {
        this.db = db;
    }

    /**
     * add the packType to the PackTypes database and return the PackType object
     *
     * @param type
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    @Override
    public PackType addPackType(String type) throws SQLException, ClassNotFoundException {
        try (Connection c = db.createConnection();
             PreparedStatement s1 = c.prepareStatement("INSERT OR IGNORE INTO PackTypes (name) VALUES (?)")) {

            s1.setString(1, type);
            s1.execute();

            try (PreparedStatement s2 = c.prepareStatement("SELECT id FROM PackTypes WHERE name LIKE ?")) {
                s2.setString(1, type);
                try (ResultSet rs = s2.executeQuery()) {
                    int id = rs.getInt("id");
                    return new PackType(id, type);
                }
            }
        }
    }

    public ArrayList<PackType> getPackTypes() throws SQLException, ClassNotFoundException {
        ArrayList<PackType> packs = new ArrayList<PackType>();

        try (Connection c = db.createConnection();
             PreparedStatement st = c.prepareStatement("SELECT * FROM PackTypes");
             ResultSet rs = st.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String typeName = rs.getString("name");
                PackType p = new PackType(id, typeName);
                packs.add(p);
            }
            return packs;
        }
    }
}
