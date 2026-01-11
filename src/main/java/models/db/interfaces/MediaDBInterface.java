package models.db.interfaces;

import java.sql.SQLException;
import java.util.ArrayList;

public interface MediaDBInterface {

    void addMediaFile(int cardId, String UUID, String extension) throws SQLException, ClassNotFoundException;

    ArrayList<String> getMediaFile(int cardId) throws SQLException, ClassNotFoundException;
}
