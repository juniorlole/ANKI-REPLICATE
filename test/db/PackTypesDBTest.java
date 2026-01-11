package db;

import models.db.dao.CardsDB;
import models.db.dao.PackTypesDB;
import models.dto.PackType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class PackTypesDBTest extends DatabaseTest {
    CardsDB.PackTypesDBInterface packTypesDB;

    @Override
    @BeforeEach
    public void beforeEach() throws SQLException, IOException, ClassNotFoundException {
        super.beforeEach();
        packTypesDB = new PackTypesDB(testDBConn.db);
    }

    @Test
    void addPackType() throws SQLException, IOException, ClassNotFoundException {
        // Add types
        PackType[] packTypes = {
                packTypesDB.addPackType("DummyPackType1"),
                packTypesDB.addPackType("DummyPackType2"),
                packTypesDB.addPackType("DummyPackType3"),
                packTypesDB.addPackType("DummyPackTypeDuplicate"),
                packTypesDB.addPackType("DummyPackTypeDuplicate"),
                packTypesDB.addPackType("DummyPackTypeReallyLongStringMightOverflow")
        };

        // Check returned objects - we already added 2 categories in before each,
        // so the ids should start from 3 now (aka categories.length + 1)
        int idsOffset = categories.length;
        assertEquals(1 + idsOffset, packTypes[0].getId());
        assertEquals("DummyPackType1", packTypes[0].getName());
        assertEquals(2 + idsOffset, packTypes[1].getId());
        assertEquals("DummyPackType2", packTypes[1].getName());
        assertEquals(3 + idsOffset, packTypes[2].getId());
        assertEquals("DummyPackType3", packTypes[2].getName());
        assertEquals(4 + idsOffset, packTypes[3].getId());
        assertEquals("DummyPackTypeDuplicate", packTypes[3].getName());
        assertEquals(4 + idsOffset, packTypes[4].getId());
        assertEquals("DummyPackTypeDuplicate", packTypes[4].getName());
        assertEquals(6 + idsOffset, packTypes[5].getId());
        assertEquals("DummyPackTypeReallyLongStringMightOverflow", packTypes[5].getName());

        // Check if the database contains the added types
        PreparedStatement s = testDBConn.c.prepareStatement("SELECT name FROM PackTypes where id > ?");
        s.setInt(1, idsOffset);

        ResultSet r = s.executeQuery();

        r.next();
        assertEquals("DummyPackType1", r.getString(1));
        r.next();
        assertEquals("DummyPackType2", r.getString(1));
        r.next();
        assertEquals("DummyPackType3", r.getString(1));
        r.next();
        assertEquals("DummyPackTypeDuplicate", r.getString(1));
        r.next();
        assertEquals("DummyPackTypeReallyLongStringMightOverflow", r.getString(1));

        assertFalse(r.next());

        r.close();
        s.close();
    }
}
