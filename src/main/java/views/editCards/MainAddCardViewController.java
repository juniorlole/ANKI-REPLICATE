package views.editCards;

import interfaces.editCards.MainAddCardController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class MainAddCardViewController implements interfaces.editCards.MainAddCardViewController {
    private MainAddCardController listener;

    public void setListener(MainAddCardController listener) {
        this.listener = listener;
    }

    /**
     * display card form to create structural questions
     *
     * @param event
     */
    @FXML
    void displayStructuralCard(ActionEvent event) {
        listener.onAddStructuralCard();
    }

    /**
     * display card form to create multiple choice questions
     *
     * @param event
     */
    @FXML
    void handleMcqClick(ActionEvent event) {
        listener.onAddMcqCard();
    }

    /**
     * return to main screen page
     *
     * @param event
     */
    @FXML
    void handleBackClick(ActionEvent event) {
        listener.onBack();
    }
}
