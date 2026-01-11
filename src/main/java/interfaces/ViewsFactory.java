package interfaces;

import interfaces.addDeck.AddDeckViewController;
import interfaces.addDeck.AddTypeViewController;
import interfaces.auth.ChangePasswordViewController;
import interfaces.auth.LoginViewController;
import interfaces.editCards.*;
import interfaces.misc.ExerciseImageViewController;
import interfaces.misc.ExerciseVideoViewController;
import interfaces.misc.ExerciseViewController;
import interfaces.misc.HomeViewController;
import javafx.stage.Stage;

import java.io.IOException;

public interface ViewsFactory {
    LoginViewController createLoginView(Stage stage) throws IOException;

    ChangePasswordViewController createChangePasswordView(Stage stage) throws IOException;

    HomeViewController createHomeView(Stage stage) throws IOException;

    AddDeckViewController createAddDeckView(Stage stage) throws IOException;

    AddTypeViewController createAddTypeView(Stage stage) throws IOException;

    ExerciseViewController createExerciseView(Stage stage) throws IOException;

    ExerciseImageViewController createImageViewController(Stage stage) throws IOException;


    MainAddCardViewController createMainAddCardViewController(Stage stage) throws IOException;

    AddMcqCardViewController createAddMcqCardView(Stage stage) throws IOException;

    AddMcqOptionViewController createAddMcqOptionView(Stage stage) throws IOException;

    AddStructuralCardViewController createAddStructuralCardView(Stage stage) throws IOException;

    EditCardsViewController createEditCardsView(Stage stage) throws IOException;

    EditCardFormViewController createEditCardFormView(Stage editCardPopup) throws IOException;

    ExerciseVideoViewController createVideoViewController(Stage editCardPopup) throws IOException;
}
