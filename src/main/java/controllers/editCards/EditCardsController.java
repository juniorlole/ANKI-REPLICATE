package controllers.editCards;

import interfaces.ViewsFactory;
import interfaces.editCards.EditCardFormViewController;
import interfaces.editCards.EditCardsViewController;
import javafx.stage.Stage;
import models.GlobalState;
import models.Session;
import models.Utils;
import models.db.Database;
import models.db.dao.CardsDB;
import models.db.dao.MediaDB;
import models.db.dao.PacksDB;
import models.db.interfaces.CardsDBInterface;
import models.db.interfaces.MediaDBInterface;
import models.db.interfaces.PacksDBInterface;
import models.dto.Card;
import models.dto.Pack;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.UUID;

public class EditCardsController implements interfaces.editCards.EditCardsController, interfaces.editCards.EditCardFormController {
    private final GlobalState globalState = GlobalState.getInstance();
    public Session session = Session.getInstance();
    Database database = this.session.getDb();
    private final Listener listener;
    private final Stage stage;
    private Stage editCardPopup;
    private EditCardsViewController editCardsViewController;

    private final ViewsFactory viewsFactory;

    public EditCardsController(Stage primaryStage, Listener listener, ViewsFactory viewsFactory) throws SQLException, IOException, ClassNotFoundException {
        this.stage = primaryStage;
        this.listener = listener;
        this.viewsFactory = viewsFactory;
    }

    public void show() throws IOException, SQLException, ClassNotFoundException {
        this.editCardsViewController = viewsFactory.createEditCardsView(this.stage);

        this.editCardsViewController.setListener(this);
        this.editCardsViewController.setupView(this.getPack());

        this.stage.show();
    }

    @Override
    public void onEditCard(int cardId) {
        if (cardId == -1) {
            listener.handleError("Error", "Please select a card to delete");
            return;
        }

        try {
            globalState.setCurrentCardId(cardId);

            this.editCardPopup = new Stage();

            EditCardFormViewController editCardFormViewController = viewsFactory.createEditCardFormView(editCardPopup);

            editCardFormViewController.setListener(this);
            editCardFormViewController.setupView(this.getSelectedCard().getQuestion(), this.getSelectedCard().getResponse());

            editCardPopup.setTitle("EDIT CARD");
            editCardPopup.show();

            editCardPopup.setOnHidden(event -> {
                this.editCardPopup = null;

                try {
                    this.editCardsViewController.refresh(this.getPack());
                } catch (SQLException | ClassNotFoundException ex) {
                    listener.handleError("Error", "Error while retrieving the cards");
                }
            });
        } catch (Exception e) {
            listener.handleError("Error", "Error while loading the edit screen");
        }
    }

    public int addCard(int frontType, int backType, int score, String front, String back) throws SQLException, ClassNotFoundException, IOException {
        return this.addCard(frontType, backType, score, front, back, new String[]{});
    }

    /***
     * Adds a card to the database, and
     * @param frontType     the type of the question
     * @param backType      the type of the answer
     * @param score         the score of the card
     * @param front         the question on the front
     * @param back          the correct answer on the back
     * @param mediaPaths    the paths to the media files used in the text on the card
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public int addCard(int frontType, int backType, int score, String front, String back, String[] mediaPaths) throws SQLException, ClassNotFoundException, IOException {
        // Add card to database
        CardsDBInterface cardsDB = new CardsDB(database);
        int cardId = cardsDB.addCard(frontType, backType, globalState.getCurrentPackId(), score, front, back);

        // Copy media files to local media folder
        Path mediaFolder = Paths.get("media");

        // -- Create directory if it doesn't exist yet
        Files.createDirectories(mediaFolder);

        // -- Copy files to directory and change name to UUID so duplicate file names will not overwrite
        for (String mediaPath : mediaPaths) {
            File originalMediaFile = new File(mediaPath);
            File copiedFile = Utils.copyFileToMedia(originalMediaFile);
            String extension = copiedFile.getName().split("\\.")[1];
            String uuid = copiedFile.getName().split("\\.")[0];
            // Add file to database
            MediaDBInterface mediaDB = new MediaDB(database);
            mediaDB.addMediaFile(cardId, uuid, extension);
        }

        return cardId;
    }

    public Card getSelectedCard() throws SQLException, ClassNotFoundException {
        if (globalState.getCurrentCardId() == -1) {
            return null;
        }

        return this.getCard(globalState.getCurrentCardId());
    }

    public Card getCard(int id) throws SQLException, ClassNotFoundException {
        return this.getPack().getCards()
                .stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
    }

    private Pack getPack() throws SQLException, ClassNotFoundException {
        PacksDBInterface packsDB = new PacksDB(database);
        return packsDB.getPack(globalState.getCurrentPackId());
    }

    public void editCard(String question, String response) throws SQLException, ClassNotFoundException {
        Card currentCard = getSelectedCard();
        CardsDBInterface cardsDB = new CardsDB(database);
        cardsDB.updateCard(currentCard.getId(), currentCard.getFrontType().getValue(), currentCard.getBackType().getValue(), currentCard.getPackId(), currentCard.getPoint(), question, response);
    }

    @Override
    public void onBack() {
        listener.showHomeScreen();
    }

    @Override
    public void onAddCard() {
        listener.showAddCardScreen();
    }

    @Override
    public void onDeleteCard(int cardId) {
        if (cardId == -1) {
            listener.handleError("Error", "Please select a card to delete");
            return;
        }

        try {
            CardsDBInterface cardsDB = new CardsDB(database);
            cardsDB.deleteCard(cardId);
            this.editCardsViewController.refresh(this.getPack());
        } catch (Exception e) {
            listener.handleError("Error", e.getMessage());
        }
    }

    @Override
    public void onSubmit(String question, String response) {
        if (question.isEmpty() || response.isEmpty()) {
            listener.handleError("Error", "Question and response cannot be empty");
            return;
        }

        try {
            this.editCard(question, response);
            this.editCardPopup.close();
        } catch (Exception e) {
            listener.handleError("Error", e.getMessage());
        }
    }

    public interface Listener {
        void showHomeScreen();

        void showAddCardScreen();

        void handleError(String title, String message);
    }
}
