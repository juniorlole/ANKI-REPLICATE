package controllers.editCards;

import interfaces.ViewsFactory;
import interfaces.editCards.AddStructuralCardViewController;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import models.GlobalState;
import models.Session;
import models.Utils;
import models.db.dao.CardsDB;
import models.db.dao.MediaDB;
import models.db.interfaces.CardsDBInterface;
import models.dto.CardType;

import java.io.File;

public class AddStructuralCardController implements interfaces.editCards.AddStructuralCardController {
    private final Stage stage;
    private final Listener listener;
    private AddStructuralCardViewController addStructuralCardViewController;
    private final GlobalState globalState = GlobalState.getInstance();

    private final ViewsFactory viewsFactory;

    private File file;
    private boolean hasFile = false;

    public AddStructuralCardController(Stage primaryStage, Listener listener, ViewsFactory viewsFactory) {
        this.stage = primaryStage;
        this.listener = listener;
        this.viewsFactory = viewsFactory;
    }

    public void show() {
        try {
            this.addStructuralCardViewController = viewsFactory.createAddStructuralCardView(this.stage);
            addStructuralCardViewController.setListener(this);

            this.stage.show();
        } catch (Exception e) {
            listener.handleError("Can't show add card screen", "An error occurred while trying to show the add card screen");
        }
    }

    @Override
    public void onCancel() {
        listener.showAddCardScreen();
    }

    @Override
    public void onAddCard(String front, String back) {
        if (front.isEmpty() || back.isEmpty()) {
            listener.handleError("Error", "Please fill all the fields");
            return;
        }
        try {
            CardType cardTDefault= hasFile ? CardType.MEDIA_CARD : CardType.TEXT;
            CardsDBInterface cardsDB = new CardsDB(Session.getInstance().getDb());
            int cardId = cardsDB.addCard(
                    cardTDefault.getValue(),
                    CardType.TEXT.getValue(),
                    globalState.getCurrentPackId(),
                    0, front, back
            );
            if (hasFile) {
                File copiedFile = Utils.copyFileToMedia(file);
                String extension = copiedFile.getName().split("\\.")[1];
                String uuid = copiedFile.getName().split("\\.")[0];
                MediaDB mediaDB = new MediaDB(Session.getInstance().getDb());
                mediaDB.addMediaFile(cardId,uuid,extension);
                hasFile = false;
                file = null;
            }

            listener.handleInfo("Success", "Card added successfully");
            this.addStructuralCardViewController.clearInputs();
        } catch (Exception e) {
            listener.handleError("Error", "An error occurred while trying to add the card");
        }
    }
    @Override
    public void handleImportMedia() {
        FileChooser fc =  new FileChooser();
        fc.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Media MP4/PNG/MP3" ,"*.mp4","*.png","*.mp3"));
        file = fc.showOpenDialog(this.stage);
        if (file !=null){
            hasFile = true;
            addStructuralCardViewController.setMediaLabel(file.getName());
        }

    }


    public interface Listener {
        void showAddCardScreen();

        void handleError(String title, String message);

        void handleInfo(String title, String message);
    }

}
