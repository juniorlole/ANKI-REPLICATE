package db;

import models.db.dao.ChoicesDB;
import models.db.interfaces.ChoicesDBInterface;
import models.dto.Choice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ChoiceDBTest extends DatabaseTest {
    ChoicesDBInterface choicesDB;

    @Override
    @BeforeEach
    public void beforeEach() throws SQLException, IOException, ClassNotFoundException {
        super.beforeEach();
        choicesDB = new ChoicesDB(testDBConn.db);
    }

    @Test
    public void addChoices() throws SQLException, ClassNotFoundException {
        //Add choices
        ArrayList<Choice> choices = new ArrayList<>();
        Choice choice1 = new Choice(10, "Lisbon", true);
        Choice choice2 = new Choice(20, "Paris", false);
        Choice choice3 = new Choice(30, "London", false);
        choices.add(choice1);
        choices.add(choice2);
        choices.add(choice3);
        choicesDB.addChoices(3, choices);

        //Check if the choices has been added to the db
        Statement s = testDBConn.c.createStatement();
        ResultSet r = s.executeQuery("SELECT * FROM Choices WHERE cardId = 3;");
        assertTrue(r.next());

        assertEquals(r.getString("choiceText"), "Lisbon");
        assertTrue(r.getBoolean("isCorrect"));
        assertTrue(r.next());

        assertEquals(r.getString("choiceText"), "Paris");
        assertFalse(r.getBoolean("isCorrect"));
        assertTrue(r.next());

        assertEquals(r.getString("choiceText"), "London");
        assertFalse(r.getBoolean("isCorrect"));
        assertFalse(r.next()); // r should contain only 3 choices

        r.close();
        s.close();
    }

    @Test
    public void getChoices() throws SQLException, ClassNotFoundException {
        ArrayList<Choice> dbChoices = choicesDB.getChoices(4);
        ArrayList<Choice> expectedChoices = new ArrayList<>();
        expectedChoices.add(new Choice(1, "Manchester", false));
        expectedChoices.add(new Choice(2, "Liverpool", false));
        expectedChoices.add(new Choice(3, "London", true));

        assertEquals(3, dbChoices.size()); // We should get 3 choices
        // Test if we get what we expect
        for (int i = 0; i < dbChoices.size(); i++) {
            assertEquals(dbChoices.get(i).getCardId(), expectedChoices.get(i).getCardId());
            assertEquals(dbChoices.get(i).getChoiceText(), expectedChoices.get(i).getChoiceText());
            assertEquals(dbChoices.get(i).isCorrect(), expectedChoices.get(i).isCorrect());
        }
    }

    @Test
    public void modifyChoice() throws SQLException, ClassNotFoundException {
        //We'll modify the choice which has id 1 ("Manchester");
        choicesDB.modifyChoice(1, false, "Birmingham");

        //Check if the choice has been modified in the db
        Statement s = testDBConn.c.createStatement();
        ResultSet r = s.executeQuery("SELECT * FROM Choices WHERE id = 1;");

        assertTrue(r.next());
        assertEquals(1, r.getInt("id"));
        assertEquals("Birmingham", r.getString("choiceText"));
        assertFalse(r.getBoolean("isCorrect"));
        assertFalse(r.next());

        r.close();
        s.close();
    }

    @Test
    public void deleteChoice() throws SQLException, ClassNotFoundException {
        // Test with a negative ID
        assertThrows(IllegalArgumentException.class, () -> choicesDB.deleteChoice(-5));

        //Test to delete the choice which has id 1 ("Manchester");
        choicesDB.deleteChoice(1);

        //Check if the choice has been deleted from the db
        Statement s = testDBConn.c.createStatement();
        ResultSet r = s.executeQuery("SELECT * FROM Choices WHERE id = 1;");

        assertFalse(r.next()); // Check if the result is empty

        r.close();
        s.close();
    }
}
