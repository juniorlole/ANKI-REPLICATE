package views.editCards;

import interfaces.editCards.EditCardsController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import models.dto.Card;
import models.dto.Pack;

import java.sql.SQLException;

public class EditCardsViewController implements interfaces.editCards.EditCardsViewController {
    @FXML
    private Label deckName;

    @FXML
    private TableColumn<Card, Integer> idColumn;

    @FXML
    private TableColumn<Card, String> questionColumn;

    @FXML
    private TableColumn<Card, String> responseColumn;

    @FXML
    private TableView<Card> table;
    private ObservableList<Card> cardsObservableList;

    private EditCardsController listener;

    public void setListener(EditCardsController listener) {
        this.listener = listener;
    }

    public void setupView(Pack pack) {
        deckName.setText(pack.getName());

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        questionColumn.setCellValueFactory(new PropertyValueFactory<>("question"));
        responseColumn.setCellValueFactory(new PropertyValueFactory<>("response"));

        refresh(pack);
    }

    public void refresh(Pack pack) {
        cardsObservableList = FXCollections.observableList(pack.getCards());
        table.setItems(cardsObservableList);
    }

    private int getSelectedCardId() {
        return table.getSelectionModel().getSelectedItem() != null
                ? table.getSelectionModel().getSelectedItem().getId()
                : -1;
    }

    @FXML
    void handleBackClick(ActionEvent event) {
        listener.onBack();
    }

    @FXML
    void handleDeleteClick(ActionEvent event) throws SQLException, ClassNotFoundException {
        listener.onDeleteCard(getSelectedCardId());
    }

    @FXML
    void handleEditClick(ActionEvent event) {
        listener.onEditCard(getSelectedCardId());
    }

    public void handleAddCardClick(ActionEvent actionEvent) {
        listener.onAddCard();
    }
}
