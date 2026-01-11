package views.misc;

import interfaces.misc.HomeController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import models.dto.Pack;
import models.dto.PackType;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HomeViewController implements interfaces.misc.HomeViewController {
    public TableColumn<Pack, Integer> deckId;
    public TableColumn<Pack, String> deckName;
    public TableColumn<Pack, String> deckType;
    public ComboBox<String> filterBox;
    public Button filterButton;

    @FXML
    Label nameDisplay;

    @FXML
    private TableView<Pack> deckTable;

    private String selectedCategory = null;
    private ArrayList<Pack> packs;

    public void setPacks(ArrayList<Pack> packs) {
        this.packs = packs;
    }

    HomeController listener;


    public void setListener(HomeController listener) {
        this.listener = listener;
    }

    public void setupView(String username) {
        this.nameDisplay.setText("Welcome " + username);
        this.setupTableColumns();
        this.refreshView();
    }

    private void setupTableColumns() {
        // set up the columns, the getters are: id(), name(), and categories() without `get` prefix
        this.deckId.setCellValueFactory(new PropertyValueFactory<>("id"));
        this.deckName.setCellValueFactory(new PropertyValueFactory<>("name"));
        this.deckType.setCellValueFactory(new PropertyValueFactory<>("categories"));
    }

    public void refreshView() {
        this.deckTable.getItems().setAll(this.getFilteredPacks());
        this.setupFilterBox();
    }

    /**
     * return all the packs corresponding to the filter and
     */
    public ArrayList<Pack> getFilteredPacks() {
        if (this.selectedCategory == null || this.selectedCategory.equals("None"))
            return this.packs;

        return this.packs.stream()
                .filter(pack -> pack.getCategories().stream()
                        .anyMatch(type -> type.getName().equals(this.selectedCategory)))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    /**
     * Get all the different possible categories in a list of packs
     *
     * @param packs the list of packs
     * @return the different possible categories
     */
    public ArrayList<String> getAllPackTypes(ArrayList<Pack> packs) {
        return packs.stream()
                .flatMap(pack -> pack.getCategories().stream())
                .map(PackType::getName)
                .distinct()
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    /**
     * Set up the filter box with the possible categories
     */
    public void setupFilterBox() {
        ObservableList<String> cat = FXCollections.observableArrayList(getAllPackTypes(this.packs));
        cat.add(0, "None");
        filterBox.setItems(cat);
    }

    @FXML
    void handleAddDeckClick(MouseEvent event) {
        listener.onAddDeck();
    }

    /**
     * @return The id of the selected deck in the main screen, -1 if no deck was selected
     */
    int getSelectedDeckId() {
        return isDeckSelected() ? deckTable.getSelectionModel().getSelectedItem().getId() : -1;
    }

    /**
     * @return True if a deck is selected, false otherwise
     */
    boolean isDeckSelected() {
        return deckTable.getSelectionModel().getSelectedItem() != null;
    }

    public void handleDeleteDeckClick(ActionEvent actionEvent) throws SQLException, ClassNotFoundException {
        listener.setSelectedDeckId(getSelectedDeckId());
        listener.onDeleteDeck();
    }

    public void handleLogOut(MouseEvent mouseEvent) {
        listener.onLogOut();
    }

    /**
     * Filter the deck with the selected category
     */
    public void handleFilterDecks(ActionEvent actionEvent) {
        this.selectedCategory = filterBox.getValue();
        this.refreshView();
    }

    /**
     * Get a particular pack to display its cards in display cards
     */
    public void handleEditCardsClick(ActionEvent actionEvent) throws IOException {
        listener.setSelectedDeckId(getSelectedDeckId());
        listener.onEditCards();
    }

    /**
     * Displays the exercise window of the currently selected deck
     *
     * @param actionEvent Passed by JavaFX
     */
    public void handleExerciseClick(ActionEvent actionEvent) {
        listener.setSelectedDeckId(getSelectedDeckId());
        listener.onExercise();
    }

    public void handleImportDeckClick(ActionEvent actionEvent) {
        String OS = System.getProperty("os.name", "generic").toLowerCase();
        String rootPath = System.getProperty("user.dir");
        String folderPath = OS.contains("win") ? rootPath + "\\exports\\" : rootPath + "/exports/";
        String fileName = "deck_list.xml";
        String filePath = OS.contains("win") ? folderPath + "\\" + fileName : folderPath + "/" + fileName;
        //listener.exportDeck(getFilteredPacks(), filePath);
        listener.exportDataToXML(filePath);
    }

    public void handleImportedDecks(ActionEvent actionEvent) throws SQLException, ParserConfigurationException, IOException, ClassNotFoundException, SAXException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importing deck file !");
        String fileName = fileChooser.showOpenDialog(new Stage()).getAbsolutePath();
        listener.importDeck(fileName);
    }
}
