package models.dto;

import java.util.ArrayList;
import java.util.UUID;

public class MediaCard extends Card {



    private String nameFile;

    private String extension;

    public MediaCard(int id, int packId, int point, String front, String back, String nameFile,String extension) {
        super(id, 2, 0, packId, point, front, back);
        this.nameFile = nameFile;
        this.extension = extension;
    }
    public String getExtension() {
        return extension;
    }
    public String getNameFile() {
        return nameFile;
    }
}
