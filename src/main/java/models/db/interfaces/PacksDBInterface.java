package models.db.interfaces;

import models.dto.Pack;
import models.dto.PackType;

import java.sql.SQLException;
import java.util.ArrayList;

public interface PacksDBInterface {
    int addPack(String name, int user_id, ArrayList<PackType> packTypes) throws SQLException, ClassNotFoundException;

    Pack getPack(int packId) throws SQLException, ClassNotFoundException;

    ArrayList<Pack> getPacks(int userId, ArrayList<PackType> categories) throws SQLException, ClassNotFoundException;

    ArrayList<Pack> getPacks(int userId) throws SQLException, ClassNotFoundException;

    void editPackName(int pack_id, String name) throws SQLException, ClassNotFoundException;

    boolean deletePack(int pack_id) throws SQLException, ClassNotFoundException;
}
