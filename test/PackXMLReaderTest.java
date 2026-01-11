import db.TestDatabaseConnection;
import models.PackXMLReader;
import models.dto.Card;
import models.dto.Choice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PackXMLReaderTest {
    TestDatabaseConnection testDBConn = new TestDatabaseConnection();

    @BeforeEach
    public void beforeEach() throws ClassNotFoundException, SQLException, IOException, ParserConfigurationException, SAXException {
        testDBConn.beforeEach();
        testDBConn.db.init();
        PackXMLReader reader = new PackXMLReader(1, testDBConn.db);
        reader.readPack("test/dummyFiles/test.xml");
    }

    @AfterEach
    public void afterEach() throws SQLException {
        testDBConn.afterEach();
    }


    @Test
    public void testChoices() throws SQLException {

        // Test the choices
        PreparedStatement s = testDBConn.c.prepareStatement("SELECT * FROM Choices");

        ResultSet rs = s.executeQuery();
        ArrayList<Choice> choices = new ArrayList<>();
        Choice choice1 = new Choice(1, "London", false);
        Choice choice2 = new Choice(2, "New York", false);
        Choice choice3 = new Choice(3, "Paris", true);
        Choice choice4 = new Choice(4, "Tokyo", false);
        choices.add(choice1);
        choices.add(choice2);
        choices.add(choice3);
        choices.add(choice4);
        int i = 0;
        while (rs.next()) {
            assertEquals(choices.get(i).getChoiceText(), rs.getString("choiceText"));
            assertEquals(choices.get(i).isCorrect(), rs.getBoolean("isCorrect"));
            i++;
        }
        rs.close();
        s.close();
    }


    @Test
    public void testCards() throws SQLException {
        //Test the cards
        ArrayList<Card> cards = new ArrayList<>();
        Card card1 = new Card(1, 1, 1, 1, 10,
                "What is the capital of France?", "Paris");
        Card card2 = new Card(2, 0, 0, 1, 15,
                "What is the highest mountain in the world?", "Mount Everest");
        Card card3 = new Card(3,2,2,1,20,
                "What is the capital of Belgium ?","Brussels");
        cards.add(card1);
        cards.add(card2);
        cards.add(card3);
        PreparedStatement s = testDBConn.c.prepareStatement("SELECT * FROM Cards");
        ResultSet rs = s.executeQuery();
        int i = 0;

        while (rs.next()) {
            assertEquals(cards.get(i).getId(), rs.getInt("id"));
            assertEquals(cards.get(i).getFrontType().getValue(), rs.getInt("frontType"));
            assertEquals(cards.get(i).getBackType().getValue(), rs.getInt("backType"));
            assertEquals(cards.get(i).getPackId(), rs.getInt("packId"));
            assertEquals(cards.get(i).getQuestion(), rs.getString("front"));
            assertEquals(cards.get(i).getResponse(), rs.getString("back"));
            assertEquals(cards.get(i).getPoint(), rs.getInt("lPoint"));
            i++;
        }
        rs.close();
        s.close();
    }


    @Test
    public void testCategories() throws SQLException {
        PreparedStatement s = testDBConn.c.prepareStatement("SELECT * FROM PackPackType");
        ResultSet rs = s.executeQuery();

        int i = 1;
        while (rs.next()) {
            assertEquals(1, rs.getInt("packId"));
            assertEquals(i, rs.getInt("packTypeId"));
            i++;
        }
        s.close();
        rs.close();
    }
}
