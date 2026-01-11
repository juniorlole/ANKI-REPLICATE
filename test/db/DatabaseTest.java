package db;

import models.dto.PackType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;


class DatabaseTest {
    private final int testUserId = 1;
    PackType[] categories = new PackType[2];

    TestDatabaseConnection testDBConn = new TestDatabaseConnection();

    // ###########################
    // ########## Setup ##########
    // ###########################
    @BeforeEach
    // Runs before each test
    public void beforeEach() throws ClassNotFoundException, SQLException, IOException {
        testDBConn.beforeEach();

        testDBConn.db.init();

        // manually adding user to the db: username = test / pwd = test
        PreparedStatement s = testDBConn.c.prepareStatement("INSERT INTO Users (id, username, password, salt) VALUES (?, ?, ?, ?)");
        s.setInt(1, testUserId);
        s.setString(2, "test");
        s.setString(3, "gciMMOuksCZ5yewWODIvJg==");
        s.setString(4, "y3At16Vtf99LRODBdFurkg==");
        s.execute();

        // manually adding pack types to the db
        PackType computerScience = new PackType(1, "Computer science");
        PackType science = new PackType(2, "Science");

        // add the CS type
        s = testDBConn.c.prepareStatement("INSERT OR IGNORE INTO PackTypes (id, name) VALUES (?, ?)");
        s.setInt(1, computerScience.getId());
        s.setString(2, computerScience.getName());
        s.execute();

        // add the science type
        s.setInt(1, science.getId());
        s.setString(2, science.getName());
        s.execute();

        // fill in the global array of pack types to be used later!!
        categories[0] = computerScience;
        categories[1] = science;

        // manually adding packs to the db with their types
        addPackManually(1, "Revise lessons", testUserId);
        addTypeToPackManually(1, computerScience.getId());
        addTypeToPackManually(1, science.getId());

        addPackManually(2, "Question for a champion", testUserId);
        addTypeToPackManually(2, computerScience.getId());
        addTypeToPackManually(2, science.getId());

        addPackManually(3, "A Computer science pack", testUserId);
        addTypeToPackManually(3, computerScience.getId());

        addPackManually(4, "A science pack", testUserId);
        addTypeToPackManually(4, science.getId());

        addPackManually(5, "A pack without any categories", testUserId);

        // manually adding cards to the db
        addCardManually(1, 1, 0, 0, "What is the capital of France?", "Paris", 1999);
        addCardManually(1, 2, 0, 0, "What is the capital of Italy?", "Rome", 1999);
        addCardManually(1, 3, 1, 0, "What is the capital of Portugal", "Lisbon", 1999);
        addCardManually(1, 4, 1, 0, "What is the capital of UK", "London", 1999);

        // manually adding choices to the db
        addChoiceManually(1, 4, "Manchester", false);
        addChoiceManually(2, 4, "Liverpool", false);
        addChoiceManually(3, 4, "London", true);
    }

    void addPackManually(int packId, String name, int userId) throws SQLException {
        PreparedStatement s = testDBConn.c.prepareStatement("INSERT INTO Packs (id, name, userId) VALUES (?, ?, ?)");
        s.setInt(1, packId);
        s.setString(2, name);
        s.setInt(3, userId);

        s.execute();
    }

    void addTypeToPackManually(int packId, int packTypeId) throws SQLException {
        PreparedStatement s = testDBConn.c.prepareStatement("INSERT INTO PackPackType (packId, packTypeId) VALUES (?, ?)");
        s.setInt(1, packId);
        s.setInt(2, packTypeId);

        s.execute();
    }

    void addCardManually(
            int packId,
            int cardId,
            int frontType,
            int backType,
            String frontText,
            String backText, int point
    ) throws SQLException {
        PreparedStatement s = testDBConn.c.prepareStatement("INSERT INTO Cards (packId, id, front, frontType, back, backType, lPoint) VALUES (?, ?, ?, ?, ?, ?, ?)");

        s.setInt(1, packId);
        s.setInt(2, cardId);
        s.setString(3, frontText);
        s.setInt(4, frontType);
        s.setString(5, backText);
        s.setInt(6, backType);
        s.setInt(7, point);

        s.execute();
    }

    void addChoiceManually(int choiceId, int cardId, String choiceText, boolean isCorrect) throws SQLException {
        PreparedStatement s = testDBConn.c.prepareStatement("INSERT INTO Choices (id,choiceText,isCorrect,cardId) VALUES (? ,?, ?, ?)");
        s.setInt(1, choiceId);
        s.setString(2, choiceText);
        s.setBoolean(3, isCorrect);
        s.setInt(4, cardId);
        s.execute();
    }

    @AfterEach
    // Runs after each test
    public void afterEach() throws SQLException {
        testDBConn.afterEach();
    }


    // ############################
    // ########## Tests  ##########
    // ############################

    @Test
    void init() throws SQLException {
        ArrayList<String> tables = new ArrayList<>();
        ArrayList<String> tablesToContain = new ArrayList<>(Arrays.asList("Users", "Packs", "PackTypes", "PackPackType", "Cards", "Choices", "Media"));

        // Check if database contains the correct tables
        Statement s = testDBConn.c.createStatement();
        ResultSet r = s.executeQuery("SELECT name FROM sqlite_master WHERE type = 'table' AND not name LIKE 'sqlite_master' AND not name LIKE 'sqlite_sequence';");

        while (r.next()) {
            tables.add(r.getString("name"));
        }

        r.close();
        s.close();

        Assertions.assertEquals(tablesToContain, tables);
    }
}