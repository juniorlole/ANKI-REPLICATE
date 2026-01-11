package views;

import interfaces.addDeck.AddDeckViewController;
import interfaces.addDeck.AddTypeViewController;
import interfaces.auth.ChangePasswordViewController;
import interfaces.auth.LoginViewController;
import interfaces.editCards.*;
import interfaces.misc.ExerciseImageViewController;
import interfaces.misc.ExerciseVideoViewController;
import interfaces.misc.ExerciseViewController;
import interfaces.misc.HomeViewController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class PrimaryLookViewsFactory implements interfaces.ViewsFactory {
    @Override
    public LoginViewController createLoginView(Stage stage) throws IOException {
        return createView(views.auth.LoginViewController.class, "login.fxml", stage);
    }

    @Override
    public ChangePasswordViewController createChangePasswordView(Stage stage) throws IOException {
        return createView(views.auth.ChangePasswordViewController.class, "changePassword.fxml", stage);
    }

    @Override
    public HomeViewController createHomeView(Stage stage) throws IOException {
        return createView(views.misc.HomeViewController.class, "home.fxml", stage);
    }

    @Override
    public AddDeckViewController createAddDeckView(Stage stage) throws IOException {
        return createView(views.addDeck.AddDeckViewController.class, "addDeck.fxml", stage);
    }

    @Override
    public AddTypeViewController createAddTypeView(Stage stage) throws IOException {
        return createPopup(views.addDeck.AddTypeViewController.class, "addType.fxml", stage);
    }

    @Override
    public ExerciseViewController createExerciseView(Stage stage) throws IOException {
        return createView(views.misc.ExerciseViewController.class, "exercise.fxml", stage);
    }

    @Override
    public ExerciseImageViewController createImageViewController(Stage editCardPopup) throws IOException {
        return createPopup(views.misc.ExerciseImageViewController.class, "exerciseImage.fxml", editCardPopup);
    }

    @Override
    public MainAddCardViewController createMainAddCardViewController(Stage stage) throws IOException {
        return createView(views.editCards.MainAddCardViewController.class, "mainAddCard.fxml", stage);
    }

    @Override
    public AddMcqCardViewController createAddMcqCardView(Stage stage) throws IOException {
        return createView(views.editCards.AddMcqCardViewController.class, "addMcqCard.fxml", stage);
    }

    @Override
    public AddMcqOptionViewController createAddMcqOptionView(Stage stage) throws IOException {
        return createPopup(views.editCards.AddMcqOptionViewController.class, "addMcqOption.fxml", stage);
    }

    @Override
    public AddStructuralCardViewController createAddStructuralCardView(Stage stage) throws IOException {
        return createView(views.editCards.AddStructuralCardViewController.class, "addStructuralCard.fxml", stage);
    }

    @Override
    public EditCardsViewController createEditCardsView(Stage stage) throws IOException {
        return createView(views.editCards.EditCardsViewController.class, "editCards.fxml", stage);
    }

    @Override
    public EditCardFormViewController createEditCardFormView(Stage editCardPopup) throws IOException {
        return createPopup(views.editCards.EditCardFormViewController.class, "editCardForm.fxml", editCardPopup);
    }

    @Override
    public ExerciseVideoViewController createVideoViewController(Stage editCardPopup) throws IOException {
        return createPopup(views.misc.ExerciseVideoViewController.class, "exerciseVideo.fxml", editCardPopup);
    }

    public <T> T createView(Class<T> viewClass, String fxmlFileName, Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(viewClass.getResource(fxmlFileName));
        loader.load();
        stage.setScene(new Scene(loader.getRoot(), 1000, 800));
        return loader.getController();
    }

    public <T> T createPopup(Class<T> viewClass, String fxmlFileName, Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(viewClass.getResource(fxmlFileName));
        loader.load();
        stage.setScene(new Scene(loader.getRoot()));
        stage.initModality(Modality.APPLICATION_MODAL);
        return loader.getController();
    }
}
