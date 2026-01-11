package db;

import models.db.dao.MediaDB;
import models.db.interfaces.MediaDBInterface;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MediaDBTest extends DatabaseTest {
    MediaDBInterface mediaDB;

    @Override
    @BeforeEach
    public void beforeEach() throws SQLException, IOException, ClassNotFoundException {
        super.beforeEach();
        mediaDB = new MediaDB(testDBConn.db);
    }

    @Test
    void addMediaFile() throws SQLException, ClassNotFoundException {

        int cardId = 15;
        String uuid = "90aefb4b-a40c-4edd-b089-f53586220b18";
        String extension = "dummy";

        // Add users
        mediaDB.addMediaFile(cardId, uuid, extension);

        // Check if database contains the correct tables
        PreparedStatement s = testDBConn.c.prepareStatement("SELECT * FROM Media WHERE cardId = ?;");
        s.setInt(1, cardId);
        ResultSet r = s.executeQuery();

        assertTrue(r.next()); // Should contain only one media file

        Assertions.assertEquals(uuid, r.getString("UUID"), "Incorrect UUID!");
        Assertions.assertEquals(extension, r.getString("extension"), "Incorrect extension!");

        Assertions.assertFalse(r.next()); // Should contain only one media file

        r.close();
        s.close();
    }
}
