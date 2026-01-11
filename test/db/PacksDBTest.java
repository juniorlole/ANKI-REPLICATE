package db;

import models.db.dao.PacksDB;
import models.db.interfaces.PacksDBInterface;
import models.dto.Card;
import models.dto.Pack;
import models.dto.PackType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class PacksDBTest extends DatabaseTest {
    PacksDBInterface packsDB;

    @Override
    @BeforeEach
    public void beforeEach() throws SQLException, IOException, ClassNotFoundException {
        super.beforeEach();
        packsDB = new PacksDB(testDBConn.db);
    }

    @Test
    void deletePack() throws SQLException, IOException, ClassNotFoundException {
        packsDB.addPack("Revise math course", 4, new ArrayList<>());

        // the case where the park exists
        assertTrue(packsDB.deletePack(1));
        // the case where the park doesn't exist
        assertFalse(packsDB.deletePack(10));
        // the case where the id is negative
        assertThrows(IllegalArgumentException.class, () -> {
            packsDB.deletePack(-3);
        });
    }

    @Test
    public void testGetPack() throws SQLException, ClassNotFoundException {
        Pack p = packsDB.getPack(1);
        assertEquals("Revise lessons", p.getName());
        ArrayList<PackType> pp = p.getCategories();
        assertTrue(pp.stream().anyMatch(type -> type.getName().equals("Computer science")));
        assertTrue(pp.stream().anyMatch(type -> type.getName().equals("Science")));
        ArrayList<Card> cards = p.getCards();
        ArrayList<PackType> categories = p.getCategories();
        for (Card card : cards) {
            if (card.getQuestion().equals("What is the capital of France?")) {
                assertEquals("Paris", card.getResponse());
            } else if (card.getQuestion().equals("What is the capital of Italy?")) {
                assertEquals("Rome", card.getResponse());
            }
        }
    }

    @Test
    public void getPackFromAUser() throws SQLException, ClassNotFoundException {
        // Without categories
        ArrayList<Pack> packs = packsDB.getPacks(1);
        assertEquals(5, packs.size());
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("Revise lessons")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("Question for a champion")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A Computer science pack")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A science pack")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A pack without any categories")));

        // With empty category list
        packs = packsDB.getPacks(1, new ArrayList<>());
        assertEquals(5, packs.size());
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("Revise lessons")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("Question for a champion")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A Computer science pack")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A science pack")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A pack without any categories")));

        // With categories
        // -- only 2 packs have exactly all the categories
        packs = packsDB.getPacks(1, new ArrayList<>() {{
            add(categories[0]);
            add(categories[1]);
        }});
        assertEquals(2, packs.size());
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("Revise lessons")));
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("Question for a champion")));

        // -- only 1 pack has exactly one category named "Computer science"
        packs = packsDB.getPacks(1, new ArrayList<>() {{
            add(categories[0]);
        }});
        assertEquals(1, packs.size());
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A Computer science pack")));

        // -- only 1 pack has exactly one category named "Science"
        packs = packsDB.getPacks(1, new ArrayList<>() {{
            add(categories[1]);
        }});
        assertEquals(1, packs.size());
        assertTrue(packs.stream().anyMatch(type -> type.getName().equals("A science pack")));
    }
}
