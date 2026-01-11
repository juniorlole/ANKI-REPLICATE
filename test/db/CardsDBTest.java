package db;

import models.db.dao.CardsDB;
import models.db.interfaces.CardsDBInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CardsDBTest extends DatabaseTest {
    CardsDBInterface cardsDB;
    private final int testUserId = 1;

    @Override
    @BeforeEach
    public void beforeEach() throws SQLException, IOException, ClassNotFoundException {
        super.beforeEach();
        cardsDB = new CardsDB(testDBConn.db);
    }

    @Test
    public void deleteCard() throws SQLException, ClassNotFoundException {
        assertTrue(cardsDB.deleteCard(2));
    }

    @Test
    public void editCards() throws SQLException, ClassNotFoundException {
        assertTrue(cardsDB.updateCard(1, 0, 0, 1, 1999, "THE CARD IS MODIFIED?", "I HOPE"));
        assertTrue(cardsDB.updateCard(2, 0, 0, 1, 1999, "Sir, are you sleeping?", "Zzzz"));
    }

    @Test
    public void getKnowledgeCard() throws SQLException, ClassNotFoundException {
        int testPacketId = 1;
        int cardTestId = 1;
        assertEquals(1999, cardsDB.getKnowledgeCard(testUserId, testPacketId, cardTestId));
    }

    @Test
    public void setKnowledgeCard() throws SQLException, ClassNotFoundException {
        int knowledgeCard = 0;
        int testPacketId = 1;

        int testCardId = 1;
        assertEquals(1999, cardsDB.getKnowledgeCard(testUserId, testPacketId, testCardId));
        cardsDB.setCardKnowledge(testUserId, testPacketId, testCardId, knowledgeCard);
        assertEquals(knowledgeCard, cardsDB.getKnowledgeCard(testUserId, testPacketId, testCardId));
    }
}
