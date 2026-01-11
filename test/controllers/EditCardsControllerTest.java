package controllers;

import controllers.editCards.EditCardsController;
import db.TestDatabaseConnection;
import models.Session;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EditCardsControllerTest {

    EditCardsController editCardsController;
    TestDatabaseConnection testDBConn = new TestDatabaseConnection();

    // ###########################
    // ########## Setup ##########
    // ###########################

    // Runs before each test
    @BeforeEach
    public void beforeEach() throws SQLException, ClassNotFoundException, IOException {
        testDBConn.beforeEach();
        testDBConn.db.init();

        Session.setIsTestingMode(true);
        this.editCardsController = new EditCardsController(null, null, null);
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
    void addCard() throws SQLException, IOException, ClassNotFoundException {
        int frontType = 1;
        int backType = 2;
        int score = 99;
        String front = "This is the front";
        String back = "This is the back";
        String[] media = new String[]{
                "test/dummyFiles/image.jpg",
                "test/dummyFiles/audio.mp3",
                "test/dummyFiles/video.mp4",
        };

        File[] originalMediaFiles = new File("media").listFiles();

        int cardId = this.editCardsController.addCard(frontType, backType, score, front, back, media);

        File[] newMediaFiles = new File("media").listFiles();

        ArrayList<File> addedMediaFiles = new ArrayList<File>();
        // Getting newly copied files
        for (File newMediaFile : newMediaFiles) {
            // Check if in originalMediaFiles
            boolean added = true;
            for (File originalMediaFile : originalMediaFiles) {
                if (originalMediaFile.equals(newMediaFile)) {
                    added = false;
                    break;
                }
            }

            // Add to list if media file was added in this test
            if (added) addedMediaFiles.add(newMediaFile);
        }

        // Checking card values
        PreparedStatement s = testDBConn.c.prepareStatement("SELECT * FROM Cards WHERE id = ?;");
        s.setInt(1, cardId);
        ResultSet r = s.executeQuery();

        if (r.next()) {
            assertEquals(frontType, r.getInt("frontType"), "Card has incorrect front type!");
            assertEquals(backType, r.getInt("backType"), "Card has incorrect back type!");
            assertEquals(score, r.getInt("lPoint"), "Card has incorrect score!");
            assertEquals(front, r.getString("front"), "Card has incorrect front string!");
            assertEquals(back, r.getString("back"), "Card has incorrect back string!");
        }

        r.close();
        s.close();

        // Checking attached media
        // -- Check if files were copied
        assertEquals(media.length, addedMediaFiles.size(), "Not all media files were copied!");

        // -- Checking inserted media rows
        s = testDBConn.c.prepareStatement("SELECT * FROM Media WHERE cardId = ?;");
        s.setInt(1, cardId);
        r = s.executeQuery();

        int amount = 0;
        Set<String> seenExtensions = new HashSet<>();
        Set<String> seenUUIDs = new HashSet<>();

        while (r.next()) {
            amount++;
            String extension = r.getString("extension");
            String UUID = r.getString("UUID");
            seenExtensions.add(extension);
            seenUUIDs.add(UUID);

            assertEquals(cardId, r.getInt("cardId"), "Media file has incorrect card id!");
        }

        // -- Check the amount of rows
        assertEquals(media.length, amount, "Not all media files were saved!");

        // -- Check the extensions
        assertTrue(seenExtensions.contains("mp3"), "Mp3 extension wasn't saved to the database!");
        assertTrue(seenExtensions.contains("jpg"), "Jpg extension wasn't saved to the database!");
        assertTrue(seenExtensions.contains("mp4"), "Mp4 extension wasn't saved to the database!");

        // -- Check if all UUIDs are inserted
        for (File addedMediaFile : addedMediaFiles) {
            assertTrue(seenUUIDs.contains(addedMediaFile.getName().split("\\.")[0]), "Not all UUIDs wre saved to the database!");
        }

        r.close();
        s.close();

        // Remove test files
        for (File addedMediaFile : addedMediaFiles) {
            addedMediaFile.delete();
        }
    }
}