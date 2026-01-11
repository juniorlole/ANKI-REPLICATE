package interfaces.addDeck;

import models.dto.PackType;

public interface AddTypeController {
    void onAddType(String typeName);

    void onChooseType(PackType type);
}
