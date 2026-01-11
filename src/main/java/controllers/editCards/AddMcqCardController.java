package controllers.editCards;

import interfaces.ViewsFactory;
import interfaces.editCards.AddMcqCardViewController;
import interfaces.editCards.AddMcqOptionViewController;
import javafx.stage.Stage;
import models.GlobalState;
import models.Session;
import models.db.dao.CardsDB;
import models.db.dao.ChoicesDB;
import models.db.interfaces.CardsDBInterface;
import models.db.interfaces.ChoicesDBInterface;
import models.dto.CardType;
import models.dto.Choice;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
public class AddMcqCardController implements
        interfaces.editCards.AddMcqCardController,
        interfaces.editCards.AddMcqOptionController {
    private final Session session = Session.getInstance();
    public final int VALID_OPTIONS_COUNT = 4;
    private final Stage stage;
    private final Listener listener;
    private final GlobalState globalState = GlobalState.getInstance();
    private Stage addOptionPopup;
    private AddMcqCardViewController addMcqCardViewController;
    private AddMcqOptionViewController addMcqOptionViewController;

    // TODO: we can be stricter when it comes to the number of options
    //  and the number of allowed correct options
    private final ArrayList<String> options = new ArrayList<>();
    private final ArrayList<Boolean> isCorrect = new ArrayList<>();
    private final ViewsFactory viewsFactory;

    public AddMcqCardController(Stage primaryStage, Listener listener, ViewsFactory viewsFactory) throws SQLException, IOException, ClassNotFoundException {
        this.stage = primaryStage;
        this.listener = listener;
        this.viewsFactory = viewsFactory;
    }

    public void show() {
        try {
            this.addMcqCardViewController = viewsFactory.createAddMcqCardView(this.stage);
            this.addMcqCardViewController.setListener(this);

            this.stage.show();
        } catch (Exception e) {
            listener.handleError("Can't show add card screen", "An error occurred while trying to show the add card screen");
        }
    }

    private void addOption(String option, boolean isCorrect) {
        this.options.add(option);
        this.isCorrect.add(isCorrect);
    }

    private void removeOption(int index) {
        this.options.remove(index);
        this.isCorrect.remove(index);
    }

    public int getOptionsCount() {
        return this.options.size();
    }

    @Override
    public void onBack() {
        listener.showAddCardScreen();
    }

    @Override
    public void onShowAddOptionUI() {
        if (this.getOptionsCount() == VALID_OPTIONS_COUNT) {
            listener.handleError("Choice number error", "Already 4 choices made");
            return;
        }

        try {
            addOptionPopup = new Stage();

            this.addMcqOptionViewController = this.viewsFactory.createAddMcqOptionView(addOptionPopup);
            addMcqOptionViewController.setListener(this);

            addOptionPopup.show();

            addOptionPopup.setOnHidden(event -> {
                this.addMcqOptionViewController = null;
                this.addOptionPopup = null;
            });
        } catch (IOException e) {
            this.listener.handleError("Error", "An error occurred while trying to show the add option screen");
        }
    }

    @Override
    public void onCancelAddingOption() {
        this.addOptionPopup.close();
    }

    @Override
    public void onAddNewOption(String option, boolean isCorrect) {
        if (this.getOptionsCount() == VALID_OPTIONS_COUNT) {
            listener.handleError("Choice number error", "Already 4 choices made");
            return;
        }

        if (option.isEmpty()) {
            listener.handleError("Error", "Please fill all the fields");
            return;
        }

        this.addOption(option, isCorrect);
        addMcqCardViewController.refresh(this.options);

        this.addOptionPopup.close();
    }


    @Override
    public void onRemoveOption(int index) {
        if (index < 0 || index >= this.getOptionsCount()) {
            listener.handleError("Error", "Invalid option index");
            return;
        }

        this.removeOption(index);
        addMcqCardViewController.refresh(this.options);
    }

    @Override
    public void onSubmit(String front) {
        if (getOptionsCount() < VALID_OPTIONS_COUNT) {
            listener.handleError("Choice number error", "4 choices are mandatory");
            return;
        }

        if (front.isEmpty()) {
            listener.handleError("Error", "Please fill in the question field");
            return;
        }

        try {
            CardsDBInterface cardsDB = new CardsDB(this.session.getDb());

            int correctQuestionIdx = isCorrect.indexOf(true);
            String correctAnswer = options.get(correctQuestionIdx);
            String back = correctAnswer != null ? correctAnswer : "";
            int cardId = cardsDB.addCard(
                    CardType.MULTIPLE_CHOICE.getValue(),
                    CardType.MULTIPLE_CHOICE.getValue(),
                    globalState.getCurrentPackId(),
                    0,
                    front,
                    back
            );
            ArrayList<Choice> choiceList = new ArrayList<>();

            for (int i = 0; i < options.size(); i++) {
                String option = options.get(i);
                boolean isCorrect = this.isCorrect.get(i);
                choiceList.add(new Choice(cardId, option, isCorrect));
            }
            ChoicesDBInterface choicesDB = new ChoicesDB(this.session.getDb());
            choicesDB.addChoices(cardId, choiceList);

            listener.showAddCardScreen();
        } catch (Exception e) {
            listener.handleError("Error", e.getMessage());
        }
    }

    public interface Listener {
        void showAddCardScreen();

        void handleError(String title, String message);
    }
}
