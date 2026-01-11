package controllers;

import controllers.editCards.AddMcqCardController;
import controllers.editCards.AddStructuralCardController;
import controllers.editCards.EditCardsController;
import controllers.editCards.MainAddCardController;
import interfaces.ViewsFactory;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import models.Session;
import views.PrimaryLookViewsFactory;

/**
 * The main controllers class initializes the main stage and the session singleton,
 * and is used to change between scenes.
 * TODO mvc: should have as responsibility to only start the application,
 *  and not changing between scenes, the assistant therefore suggested
 *  to create a new class NavigationController to handle the scene changes.
 */
public class MainController extends Application implements
        AuthController.Listener,
        HomeController.Listener,
        EditCardsController.Listener,
        AddDeckController.Listener,
        MainAddCardController.Listener,
        AddStructuralCardController.Listener,
        AddMcqCardController.Listener,
        ExerciseController.Listener {

    private Stage primaryStage;

    public Session session;

    public static void main(String[] args) {
        launch(args);
    }

    // at any point we can swap the viewsFactory with a different one,
    // for example `SecondaryLookViewsFactory` to change the look of the app
    // without needing to change the controllers
    private final ViewsFactory viewsFactory = new PrimaryLookViewsFactory();

    @Override
    public void start(Stage primaryStage) {
        try {
            this.primaryStage = primaryStage;
            this.session = Session.getInstance();
            this.showLoginScreen();
        } catch (Exception e) {
            this.handleError("Can't start application", "An error occurred while trying to start the application");
        }
    }

    public void showLoginScreen() {
        try {
            AuthController authController = new AuthController(this.primaryStage, this, viewsFactory);
            authController.showLogin();
        } catch (Exception e) {
            this.handleError("Can't show login screen", "An error occurred while trying to show the login screen");
        }
    }

    @Override
    public void showHomeScreen() {
        try {
            HomeController homeController = new HomeController(this.primaryStage, this, viewsFactory);
            homeController.show();
        } catch (Exception e) {
            this.handleError("Can't show main screen", "An error occurred while trying to show the main screen");
        }
    }

    @Override
    public void showAddDeckScreen() {
        try {
            AddDeckController addDeckController = new AddDeckController(this.primaryStage, this, viewsFactory);
            addDeckController.show();
        } catch (Exception e) {
            this.handleError("Can't show add deck screen", "An error occurred while trying to show the add deck screen");
        }
    }


    @Override
    public void showAddCardScreen() {
        try {
            MainAddCardController mainAddCardController = new MainAddCardController(this.primaryStage, this, this.viewsFactory);
            mainAddCardController.show();
        } catch (Exception e) {
            this.handleError("Can't show add card screen", "An error occurred while trying to show the add card screen");
        }
    }

    public void showAddStructuralCardScreen() {
        try {
            AddStructuralCardController addStructuralCardController = new AddStructuralCardController(this.primaryStage, this, this.viewsFactory);
            addStructuralCardController.show();
        } catch (Exception e) {
            this.handleError("Can't show add cards screen", "An error occurred while trying to show the add cards screen");
        }
    }

    public void showAddMcqCardScreen() {
        try {
            AddMcqCardController addMcqCardController = new AddMcqCardController(this.primaryStage, this, this.viewsFactory);
            addMcqCardController.show();
        } catch (Exception e) {
            this.handleError("Error", "Can't display page");
        }
    }

    @Override
    public void showEditCardsScreen() {
        try {
            EditCardsController editCardsController = new EditCardsController(this.primaryStage, this, this.viewsFactory);
            editCardsController.show();
        } catch (Exception e) {
            this.handleError("Can't show edit cards screen", "An error occurred while trying to show the display cards screen");
        }
    }


    @Override
    public void showExerciseScreen() {
        try {
            ExerciseController exerciseController = new ExerciseController(this.primaryStage, this, viewsFactory);
            exerciseController.show();
        } catch (Exception e) {
            e.printStackTrace();
            this.handleError("Can't show exercise screen", "An error occurred while trying to show the exercise screen");
        }
    }

    /**
     * Displays an error window to the user
     *
     * @param header  The title of the error window
     * @param content The body of the error window
     */
    public void handleError(String header, String content) {
        showAlert(Alert.AlertType.ERROR, header, content);
    }

    /**
     * Displays an information alert to the user
     *
     * @param header  The title of the information window
     * @param content The body of the information window
     */
    public void handleInfo(String header, String content) {
        showAlert(Alert.AlertType.INFORMATION, header, content);
    }

    private void showAlert(Alert.AlertType type, String header, String content) {
        Alert errorAlert = new Alert(type);
        errorAlert.setHeaderText(header);
        errorAlert.setContentText(content);
        errorAlert.showAndWait();
    }
}
