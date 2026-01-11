package interfaces.addDeck;

import javafx.scene.control.Label;
import models.dto.PackType;

import java.util.ArrayList;
import java.util.List;

public interface AddDeckController {
    void onCancel();

    void onShowTypePickerUI();

    void onSubmit(String title, List<Label> labels, ArrayList<PackType> packTypes);
    
}
