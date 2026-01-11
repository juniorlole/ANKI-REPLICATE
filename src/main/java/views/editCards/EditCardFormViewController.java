package views.editCards;

import interfaces.editCards.EditCardFormController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class EditCardFormViewController implements interfaces.editCards.EditCardFormViewController {
    @FXML
    private TextField questionTextField;
    @FXML
    private TextField responseTextField;
    private EditCardFormController listener;

    public void setListener(EditCardFormController listener) {
        this.listener = listener;
    }

    public void setupView(String question, String response) {
        this.questionTextField.setText(question);
        this.responseTextField.setText(response);
    }

    @FXML
    void handleEditClick(ActionEvent event) {
        listener.onSubmit(questionTextField.getText(), responseTextField.getText());
    }
}
