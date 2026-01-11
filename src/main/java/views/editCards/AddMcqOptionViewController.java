package views.editCards;

import interfaces.editCards.AddMcqOptionController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

public class AddMcqOptionViewController implements interfaces.editCards.AddMcqOptionViewController {
    @FXML
    private TextField answerTextField;
    @FXML
    private RadioButton correctAnswer;
    
    private AddMcqOptionController listener;

    public void setListener(AddMcqOptionController listener) {
        this.listener = listener;
    }

    @FXML
    void addNewAnswer(ActionEvent event) {
        listener.onAddNewOption(answerTextField.getText(), correctAnswer.isSelected());
    }

    @FXML
    void cancelForm(ActionEvent event) {
        listener.onCancelAddingOption();
    }

}
