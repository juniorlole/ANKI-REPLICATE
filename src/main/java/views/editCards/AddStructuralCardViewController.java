package views.editCards;

import interfaces.editCards.AddStructuralCardController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;

public class AddStructuralCardViewController implements interfaces.editCards.AddStructuralCardViewController {
    @FXML
    private TextField backCard;

    @FXML
    private TextField frontCard;
    @FXML
    private Label mediaLabel;

    private AddStructuralCardController listener;

    public void setListener(AddStructuralCardController listener) {
        this.listener = listener;
    }

    /**
     * Add card then Clear the inputs.
     */
    @FXML
    void addCard(ActionEvent event) throws SQLException, ClassNotFoundException, IOException {
        listener.onAddCard(frontCard.getText(), backCard.getText());
    }

    @FXML
    void handleBackClick(ActionEvent event) {
        listener.onCancel();
    }

    /**
     * Clear the inputs of AddCard.fxml page for new inputs.
     */
    public void clearInputs() {
        frontCard.clear();
        backCard.clear();
        mediaLabel.setText("(Optional) Media not added");
    }

    @Override
    public void setMediaLabel(String name) {
        mediaLabel.setText("Imported file: "+name);
    }

    @FXML
    public void handleImportMedia(ActionEvent actionEvent) {
        listener.handleImportMedia();
    }
}