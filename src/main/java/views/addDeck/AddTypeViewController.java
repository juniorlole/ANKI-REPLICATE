package views.addDeck;

import interfaces.addDeck.AddTypeController;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import models.dto.PackType;

import java.util.ArrayList;

public class AddTypeViewController implements interfaces.addDeck.AddTypeViewController {
    @FXML
    ComboBox<PackType> comboList; //ComboBox to display lists of decks
    @FXML
    private Button addTypeBtn;

    @FXML
    private TextField newCategory;

    @FXML
    private Button newCategoryBtn;

    private AddTypeController listener;

    public void setListener(AddTypeController listener) {
        this.listener = listener;
    }

    public void handleSelectType(ActionEvent event) {
        addTypeBtn.setDisable(comboList.getValue() == null);
    }

    public void handleAddTypeToDeck(ActionEvent event) {
        listener.onChooseType(comboList.getValue());
    }

    public void updateTypesList(ArrayList<PackType> packTypes) {
        comboList.setItems(FXCollections.observableArrayList(packTypes));
    }

    public void handleSaveNewType(ActionEvent event) {
        String newTypeName = newCategory.getText();
        newCategory.setText("");
        newCategoryBtn.setDisable(true);

        listener.onAddType(newTypeName);
    }

    public void handleNewTypeTextChanged(KeyEvent event) {
        newCategoryBtn.setDisable(newCategory.getText().equals(""));
    }
}
