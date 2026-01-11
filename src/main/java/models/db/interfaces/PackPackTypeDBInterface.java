package models.db.interfaces;

import models.dto.PackType;

import java.sql.SQLException;
import java.util.ArrayList;

public interface PackPackTypeDBInterface {
    void addPackTypeToPack(int packId, int typeId) throws SQLException, ClassNotFoundException;

    ArrayList<PackType> getPackTypes(int pack_id) throws SQLException, ClassNotFoundException;
}
