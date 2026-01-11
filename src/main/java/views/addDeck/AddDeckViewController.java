package views.addDeck;

import interfaces.addDeck.AddDeckController;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import models.dto.PackType;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AddDeckViewController implements interfaces.addDeck.AddDeckViewController {
    @FXML
    private TextField titleField;

    @FXML
    private ListView<Label> listTypes;

    private AddDeckController listener;

    public void setListener(AddDeckController listener) {
        this.listener = listener;
    }

    public void handleDeleteType(ActionEvent actionEvent) {
        // Get selected labels
        List<Label> selectedLabels = listTypes.getSelectionModel().getSelectedItems();

        // Remove labels from display
        List<Label> labels = listTypes.getItems();
        labels.removeAll(selectedLabels);

        listTypes.setItems(FXCollections.observableArrayList(labels));
    }

    public void handleAddTypeClick(ActionEvent actionEvent) throws IOException {
        listener.onShowTypePickerUI();
    }

    public void addType(PackType type) {
        boolean alreadyInList = listTypes
                .getItems()
                .stream()
                .anyMatch(l -> ((PackType) l.getUserData()).getId() == type.getId());

        if (alreadyInList) return;

        // Display type in list of deck types
        Label typeLabel = new Label(type.getName());
        typeLabel.setUserData(type); // Save PackType object inside label -> don't have to keep labels and PackType list in sync
        List<Label> labels = listTypes.getItems();
        labels.add(typeLabel);
        listTypes.setItems(FXCollections.observableArrayList(labels));
    }

    /**
     * This method on click creates a new deck
     */
    public void handleSubmit(ActionEvent actionEvent) {
        String title = titleField.getText();
        List<Label> labels = listTypes.getItems();

        ArrayList<PackType> packTypes = labels.stream()
                .map(l -> (PackType) l.getUserData())
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

        listener.onSubmit(title, labels, packTypes);
    }

    public void handleCancel(ActionEvent actionEvent) {
        listener.onCancel();
    }
}
