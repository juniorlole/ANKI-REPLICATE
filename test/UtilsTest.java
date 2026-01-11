package models;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;

public class UtilsTest {

    @Test
    public void testCopyFileToMedia() throws IOException {
        // Create a temporary file for testing
        File originalFile = File.createTempFile("test", ".txt");

        // Call the utility method
        File copiedFile = Utils.copyFileToMedia(originalFile);

        // Assertions
        Assertions.assertNotNull(copiedFile);
        Assertions.assertTrue(copiedFile.exists());

        // Clean up the temporary file
        originalFile.delete();
        copiedFile.delete();
    }
}