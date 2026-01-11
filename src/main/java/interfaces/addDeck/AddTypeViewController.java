package interfaces.addDeck;

import models.dto.PackType;

import java.util.ArrayList;

public interface AddTypeViewController {
    void setListener(AddTypeController listener);

    void updateTypesList(ArrayList<PackType> types);
}
