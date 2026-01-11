package controllers.editCards;

import interfaces.ViewsFactory;
import interfaces.editCards.MainAddCardViewController;
import javafx.stage.Stage;

import java.io.IOException;

public class MainAddCardController implements interfaces.editCards.MainAddCardController {
    private final Stage stage;
    private final Listener listener;

    private final ViewsFactory viewsFactory;

    public MainAddCardController(Stage primaryStage, Listener listener, ViewsFactory viewsFactory) {
        this.stage = primaryStage;
        this.listener = listener;
        this.viewsFactory = viewsFactory;
    }

    public void show() throws IOException {
        MainAddCardViewController mainAddCardViewController = viewsFactory.createMainAddCardViewController(this.stage);
        mainAddCardViewController.setListener(this);

        this.stage.show();
    }

    @Override
    public void onAddStructuralCard() {
        listener.showAddStructuralCardScreen();
    }

    @Override
    public void onAddMcqCard() {
        listener.showAddMcqCardScreen();
    }

    @Override
    public void onBack() {
        listener.showEditCardsScreen();
    }

    public interface Listener {
        void showEditCardsScreen();

        void showAddStructuralCardScreen();

        void showAddMcqCardScreen();
    }
}
