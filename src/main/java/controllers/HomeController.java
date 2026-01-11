package controllers;

import interfaces.ViewsFactory;
import interfaces.misc.HomeViewController;
import javafx.stage.Stage;
import models.GlobalState;
import models.PackXMLReader;
import models.PackXMLWriter;
import models.Session;
import models.db.dao.PacksDB;
import models.db.interfaces.PacksDBInterface;
import models.dto.Pack;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public class HomeController implements interfaces.misc.HomeController {
    private final Session session = Session.getInstance();
    private final Stage stage;
    private final Listener listener;
    private final GlobalState globalState = GlobalState.getInstance();
    private HomeViewController homeViewController;
    private ViewsFactory viewsFactory;

    public HomeController(Stage stage, Listener listener, ViewsFactory viewsFactory) throws SQLException, IOException, ClassNotFoundException {
        this.stage = stage;
        this.listener = listener;
        this.viewsFactory = viewsFactory;
    }

    public void show() throws SQLException, ClassNotFoundException, IOException {
        homeViewController = viewsFactory.createHomeView(this.stage);
        homeViewController.setListener(this);
        homeViewController.setPacks(this.getPacks());
        homeViewController.setupView(this.session.getUser().getName());

        this.stage.show();
    }

    private ArrayList<Pack> getPacks() throws SQLException, ClassNotFoundException {
        PacksDBInterface packsDB = new PacksDB(session.getDb());
        return packsDB.getPacks(this.session.getUser().getId());
    }

    @Override
    public void importDeck(String filePath) throws SQLException, ParserConfigurationException, IOException, ClassNotFoundException, SAXException {
        try {
            PackXMLReader packXMLReader = new PackXMLReader(session.getUser().getId(), session.getDb());
            packXMLReader.readPack(filePath);
            listener.handleInfo("Success", "Deck file imported with success");
        }catch (Exception e){
            listener.handleError("Error", "Error loading deck file !");
        }
    }

    @Override
    public void exportDataToXML(String fileName) {
        try{
            PackXMLWriter packXMLWriter = new PackXMLWriter(session.getUser().getId(), session.getDb());
            packXMLWriter.exportDataToXML(fileName);
            listener.handleInfo("Success", "Deck data exported with success");
        }catch (Exception e){
            listener.handleError("Error", "Error exporting deck file !");
        }
    }

    @Override
    public void onAddDeck() {
        listener.showAddDeckScreen();
    }

    @Override
    public void onLogOut() {
        this.session.setUser(null);
        listener.showLoginScreen();
    }

    @Override
    public void setSelectedDeckId(int id) {
        globalState.setCurrentPackId(id);
    }

    @Override
    public void onDeleteDeck() {
        if (globalState.getCurrentPackId() == -1) {
            listener.handleError("Error", "You need to select a deck before you can delete it.");
            return;
        }

        try {
            PacksDBInterface packsDB = new PacksDB(session.getDb());
            packsDB.deletePack(globalState.getCurrentPackId());

            globalState.setCurrentPackId(-1);
            homeViewController.setPacks(this.getPacks());
            homeViewController.refreshView();
        } catch (Exception e) {
            listener.handleError("Error", "Error while deleting deck");
        }
    }

    @Override
    public void onExercise() {
        if (globalState.getCurrentPackId() == -1) {
            listener.handleError("Error", "You need to select a deck before starting the exercise.");
            return;
        }
        listener.showExerciseScreen();
    }

    @Override
    public void onEditCards() {
        if (globalState.getCurrentPackId() == -1) {
            listener.handleError("Error", "You need to select a deck before viewing the cards.");
            return;
        }

        listener.showEditCardsScreen();
    }



    public interface Listener {
        void showAddDeckScreen();

        void showLoginScreen();

        void showExerciseScreen();

        void showEditCardsScreen();

        void handleError(String title, String message);

        void handleInfo(String title, String message);
    }
}
