package interfaces.addDeck;

import models.dto.PackType;

public interface AddDeckViewController {
    void setListener(AddDeckController listener);

    void addType(PackType type);
}
