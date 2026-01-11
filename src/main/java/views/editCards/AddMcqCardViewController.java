package views.editCards;

import interfaces.editCards.AddMcqCardController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.ArrayList;

public class AddMcqCardViewController implements interfaces.editCards.AddMcqCardViewController {

    @FXML
    private ListView<Label> answerList;

    @FXML
    private TextField questionTextField;

    private AddMcqCardController listener;

    public void setListener(AddMcqCardController listener) {
        this.listener = listener;
    }

    public void refresh(ArrayList<String> options) {
        ObservableList<Label> answerLabels = FXCollections.observableArrayList();
        for (String option : options) answerLabels.add(new Label(option));
        answerList.setItems(answerLabels);
    }

    @FXML
    void submitForm(ActionEvent event) {
        listener.onSubmit(questionTextField.getText());
    }

    @FXML
    void handleBackClick(ActionEvent event) {
        listener.onBack();
    }

    @FXML
    void handleAddOptionClick(ActionEvent event) {
        listener.onShowAddOptionUI();
    }

    @FXML
    void removeOption(ActionEvent event) {
        listener.onRemoveOption(answerList.getSelectionModel().getSelectedIndex());
    }



}
