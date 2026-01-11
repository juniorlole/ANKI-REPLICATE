package controllers;

import interfaces.ViewsFactory;
import interfaces.addDeck.AddDeckViewController;
import interfaces.addDeck.AddTypeViewController;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import models.Session;
import models.db.dao.PackTypesDB;
import models.db.dao.PacksDB;
import models.dto.PackType;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AddDeckController implements interfaces.addDeck.AddDeckController, interfaces.addDeck.AddTypeController {
    private final Session session = Session.getInstance();

    private final Stage stage;
    private Stage typeSelectorPopup;
    private final Listener listener;
    private final PacksDB packsDB;
    private final PackTypesDB packTypesDB;
    private AddDeckViewController addDeckViewController;
    private AddTypeViewController addTypeViewController;
    private final ViewsFactory viewsFactory;

    public AddDeckController(Stage stage, Listener listener, ViewsFactory viewsFactory) throws SQLException, IOException, ClassNotFoundException {
        this.stage = stage;
        this.listener = listener;
        this.viewsFactory = viewsFactory;

        this.packsDB = new PacksDB(this.session.getDb());
        this.packTypesDB = new PackTypesDB(this.session.getDb());
    }

    public void show() throws IOException {
        this.addDeckViewController = this.viewsFactory.createAddDeckView(this.stage);
        this.addDeckViewController.setListener(this);

        this.stage.show();
    }

    @Override
    public void onCancel() {
        this.goBack();
    }

    @Override
    public void onShowTypePickerUI() {
        try {
            typeSelectorPopup = new Stage();

            this.addTypeViewController = this.viewsFactory.createAddTypeView(typeSelectorPopup);

            addTypeViewController.setListener(this);
            addTypeViewController.updateTypesList(this.packTypesDB.getPackTypes());

            typeSelectorPopup.show();

            typeSelectorPopup.setOnHidden(event -> {
                this.addTypeViewController = null;
                this.typeSelectorPopup = null;
            });
        } catch (Exception e) {
            this.listener.handleError("Error", "Error while loading add type screen");
        }
    }

    @Override
    public void onSubmit(String title, List<Label> labels, ArrayList<PackType> packTypes) {
        if (title.isEmpty()) {
            this.listener.handleError("Error", "Title cannot be empty");
            return;
        }

        try {
            this.packsDB.addPack(title, this.session.getUser().getId(), packTypes);
            this.goBack();
        } catch (Exception e) {
            this.listener.handleError("Error", "Error while adding deck");
        }
    }

    private void goBack() {
        this.listener.showHomeScreen();
    }

    @Override
    public void onAddType(String typeName) {
        if (typeName.equals("")) {
            listener.handleError("Error", "Type name cannot be empty");
            return;
        }

        try {
            packTypesDB.addPackType(typeName);
            addTypeViewController.updateTypesList(this.packTypesDB.getPackTypes());
        } catch (Exception e) {
            listener.handleError("Error", "Error while adding type");
        }
    }

    @Override
    public void onChooseType(PackType type) {
        this.addDeckViewController.addType(type);
        this.typeSelectorPopup.close();
    }

    interface Listener {
        void showHomeScreen();

        void handleError(String title, String message);
    }
}
