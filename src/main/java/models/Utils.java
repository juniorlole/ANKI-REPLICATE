package models;


import models.db.dao.MediaDB;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.UUID;

/** To avoid repetive code of copying/managing  media files.
 *
 */
public final class  Utils {
    private Utils() {
        // Private constructor to prevent instantiation
    }

    public static File copyFileToMedia(File originalFile) throws IOException {
        String uuid;
        File mediaFile;
        String extension;
        Path mediaFolder = Paths.get("media");
        do {
            uuid = UUID.randomUUID().toString();
            extension = originalFile.getName().split("\\.")[1];
            mediaFile = new File(mediaFolder.toFile(), uuid+"."+extension);
        } while (mediaFile.exists());
        Files.copy(originalFile.toPath(), mediaFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return mediaFile;
    }
}
