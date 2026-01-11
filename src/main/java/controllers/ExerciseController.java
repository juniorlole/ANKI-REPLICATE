package controllers;

import interfaces.ViewsFactory;
import interfaces.misc.ExerciseImageViewController;
import interfaces.misc.ExerciseVideoViewController;
import interfaces.misc.ExerciseViewController;
import interfaces.misc.KnowledgeLevel;
import javafx.stage.Stage;
import models.GlobalState;
import models.Session;
import models.db.dao.CardsDB;
import models.db.dao.PacksDB;
import models.db.interfaces.CardsDBInterface;
import models.db.interfaces.PacksDBInterface;
import models.dto.*;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;

public class ExerciseController implements interfaces.misc.ExerciseController {

    private final Session session = Session.getInstance();
    private final GlobalState globalState = GlobalState.getInstance();

    private ExerciseViewController exerciseViewController;

    private ExerciseImageViewController exerciseImageViewController;
    private ExerciseVideoViewController exerciseVideoViewController;

    private final Stage stage;
    private Stage typeSelectorPopup;

    private final Listener listener;

    private Pack deck;
    private File file;
    // Cards of the deck in random order
    private ArrayList<Card> cards;

    // Starts with -1, so that after calling nextQuestion for the first time, it will be 0
    private int currentQuestionIdx = -1;

    // Indicates if we are waiting for the user to specify the knowledge level
    private boolean waitingForKnowledge = false;

    private final ViewsFactory viewsFactory;

    public ExerciseController(Stage primaryStage, Listener listener, ViewsFactory viewsFactory) throws SQLException, IOException, ClassNotFoundException {
        this.stage = primaryStage;
        this.listener = listener;
        this.viewsFactory = viewsFactory;
    }

    public void show() throws IOException {
        this.exerciseViewController = this.viewsFactory.createExerciseView(this.stage);
        this.exerciseViewController.setListener(this);

        this.stage.show();

        // Initialize the questions shown
        this.initialize();
        this.nextQuestion();
    }

    public void initialize() {
        try {
            // Get deck
            PacksDBInterface packsDB = new PacksDB(this.session.getDb());
            this.deck = packsDB.getPack(globalState.getCurrentPackId());
            file = null;
            // Randomize card order
            this.cards = this.deck.getCards();
            Collections.shuffle(this.cards);

            // Set Deck name
            exerciseViewController.setDeckName(this.deck.getName());
        } catch (Exception e) {
            this.listener.handleError("Error", "Error while loading cards");
        }
    }

    /**
     * Loads the next question if there is one
     *
     * @return if the next questions was loaded
     */
    public boolean nextQuestion() {
        if (this.waitingForKnowledge) return false;

        this.currentQuestionIdx++;

        boolean isLastQuestionReached = this.currentQuestionIdx == this.cards.size();
        if (isLastQuestionReached) return false;

        Card currentCard = this.cards.get(this.currentQuestionIdx);

        // Show-place to answer (e.g. dropdown)
        switch (currentCard.getBackType()) {
            case TEXT -> {
                // Open question
                exerciseViewController.setNextTextQuestion(currentCard.getQuestion(), this.currentQuestionIdx, this.cards.size());
                if (currentCard.getFrontType() == CardType.MEDIA_CARD) {
                    exerciseViewController.setMedia(((MediaCard) currentCard).getNameFile(), ((MediaCard) currentCard).getExtension());
                    file = new File("media/" + ((MediaCard) currentCard).getNameFile() + '.' + ((MediaCard) currentCard).getExtension());
                }
            }
            case MULTIPLE_CHOICE -> {
                ArrayList<Choice> choices = ((MultipleChoiceCard) currentCard).getChoices();
                exerciseViewController.setNextChoiceQuestion(currentCard.getQuestion(), this.currentQuestionIdx, this.cards.size(), choices);
            }
        }
        return true;
    }

    /**
     * Shows the answer of the current question
     */
    public void showAnswer() {
        this.waitingForKnowledge = true;

        boolean isLastQuestion = this.currentQuestionIdx == this.cards.size() - 1;

        Card currentCard = this.cards.get(this.currentQuestionIdx);

        exerciseViewController.setAnswer(currentCard, isLastQuestion);
    }

    /**
     * Sets the indicated knowledge level of the current question
     *
     * @param level The indicated knowledge level
     */
    public void indicateKnowledgeLevel(KnowledgeLevel level) {

        // Don't set knowledge level is no answer is being shown
        if (!this.waitingForKnowledge) return;
        this.waitingForKnowledge = false;

        try {
            // Getting the current knowledge level in points
            CardsDBInterface cardsDB = new CardsDB(this.session.getDb());
            Card c = cards.get(currentQuestionIdx);
            int points = cardsDB.getKnowledgeCard(this.session.getUser().getId(), deck.getId(), c.getId());

            // Altering the points according to the knowledge level
            switch (level) {
                case LOW:
                    points -= 10;
                    break;
                case INTERMEDIATE:
                    points += 5;
                    break;
                case HIGH:
                    points += 10;
                    break;
            }

            cardsDB.setCardKnowledge(this.session.getUser().getId(), deck.getId(), c.getId(), points);

            // Show the knowledge level on the screen
            exerciseViewController.showKnowledgeLevel(points, level);
        } catch (Exception e) {
            this.listener.handleError("Error", "Error while setting the knowledge level");
        }

    }

    @Override
    public int goodChoice() {
        int res = 0;
        ArrayList<Choice> choices = ((MultipleChoiceCard) this.cards.get(this.currentQuestionIdx)).getChoices();
        for (Choice c : choices) {
            if (c.isCorrect())
                break;
            else
                res = res + 1;
        }
        return res;
    }

    /**
     * Stops the exercise
     */
    public void stop() {
        this.listener.showHomeScreen();
    }

    /**
     * Finishes the exercise
     * Only allowed when the knowledge level has been indicated
     */
    public void finish() {
        if (this.waitingForKnowledge) return;
        this.listener.showHomeScreen();
    }

    public void showImageView() {
        try {
            typeSelectorPopup = new Stage();

            this.exerciseImageViewController = this.viewsFactory.createImageViewController(typeSelectorPopup);

            exerciseImageViewController.setListener(this);
            exerciseImageViewController.setImageView(file);
            typeSelectorPopup.show();

            typeSelectorPopup.setOnHidden(event -> {
                this.exerciseImageViewController = null;
                this.typeSelectorPopup = null;
            });
        } catch (Exception e) {
            this.listener.handleError("Error", "Error while loading Image");
        }

    }

    @Override
    public void showVideoView() {
        try {
            typeSelectorPopup = new Stage();

            this.exerciseVideoViewController = this.viewsFactory.createVideoViewController(typeSelectorPopup);

            exerciseVideoViewController.setListener(this);
            exerciseVideoViewController.setVideoView(file);
            typeSelectorPopup.show();

            typeSelectorPopup.setOnHidden(event -> {
                this.exerciseVideoViewController = null;
                this.typeSelectorPopup = null;
            });
        } catch (Exception e) {
            this.listener.handleError("Error", "Error while Video ");
        }
    }

    @Override
    public void closeImageView() {
        typeSelectorPopup.close();
    }

    public void closeVideoView() {
        typeSelectorPopup.close();
    }


    public interface Listener {
        void showHomeScreen();

        void handleError(String title, String message);
    }

}
