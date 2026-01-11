package controllers;

import interfaces.ViewsFactory;
import interfaces.auth.ChangePasswordController;
import interfaces.auth.ChangePasswordViewController;
import interfaces.auth.LoginController;
import interfaces.auth.LoginViewController;
import javafx.stage.Stage;
import models.Session;
import models.db.dao.UsersDB;
import models.db.interfaces.UsersDBInterface;
import models.dto.User;
import models.exceptions.UsernameAlreadyTaken;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;

public class AuthController implements LoginController, ChangePasswordController {
    private final Session session = Session.getInstance();
    private final Stage stage;
    private final Listener listener;
    private final UsersDBInterface usersDB;
    private final ViewsFactory viewsFactory;

    public AuthController(Stage stage, Listener listener, ViewsFactory viewsFactory) throws SQLException, IOException, ClassNotFoundException {
        this.stage = stage;
        this.listener = listener;
        this.usersDB = new UsersDB(session.getDb());
        this.viewsFactory = viewsFactory;
    }

    public void showLogin() throws IOException {
        LoginViewController loginViewController = this.viewsFactory.createLoginView(this.stage);
        loginViewController.setListener(this);

        this.stage.show();
    }

    public void showChangePassword() throws IOException {
        ChangePasswordViewController changePasswordViewController = this.viewsFactory.createChangePasswordView(this.stage);
        changePasswordViewController.setListener(this);

        this.stage.show();
    }

    @Override
    public void onLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            listener.handleError("Error", "Username and password cannot be empty");
            return;
        }

        try {
            boolean doesUserExist = usersDB.doesUserExist(username, password);
            if (!doesUserExist) {
                listener.handleError("Error", "Username or password is incorrect");
                return;
            }
        } catch (Exception e) {
            listener.handleError("Error", "An error occurred while checking the authentication");
            return;
        }

        try {
            this.putUserDataInSession(username);
        } catch (Exception e) {
            listener.handleError("Error", "Error while getting user data");
        }

        listener.showHomeScreen();
    }

    public void onSignup(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            listener.handleError("Error", "Username and password cannot be empty");
            return;
        }

        try {
            this.addUser(username, password);
        } catch (Exception e) {
            listener.handleError("Error creating the user", e.getMessage());
            return;
        }

        try {
            this.putUserDataInSession(username);
        } catch (Exception e) {
            listener.handleError("Error", "Error while getting user data");
        }

        listener.showHomeScreen();
    }

    private void putUserDataInSession(String username) throws SQLException, ClassNotFoundException {
        int userId = usersDB.getUserIdByUsername(username);
        session.setUser(new User(userId, username));
    }

    public void addUser(String username, String password) throws SQLException, UsernameAlreadyTaken, NoSuchAlgorithmException, InvalidKeySpecException, ClassNotFoundException {
        usersDB.addUser(username, password);
    }

    public void onForgotPassword() {
        try {
            this.showChangePassword();
        } catch (IOException e) {
            listener.handleError("Error", "Error while loading change password screen");
        }
    }

    @Override
    public void onChangePassword(String username, String newPassword) {
        if (username.isEmpty() || newPassword.isEmpty()) {
            listener.handleError("Error", "Username and password cannot be empty");
            return;
        }

        try {
            boolean success = usersDB.resetPasswordAuth(username, newPassword);
            if (!success) {
                listener.handleError("Error", "Username does not exist");
                return;
            }
        } catch (Exception e) {
            listener.handleError("Error", "An error occurred while resetting the password");
            return;
        }

        try {
            this.showLogin();
        } catch (IOException e) {
            listener.handleError("Error", "Error while loading login screen");
        }
    }

    @Override
    public void onChangePasswordCancel() {
        try {
            this.showLogin();
        } catch (IOException e) {
            listener.handleError("Error", "Error while loading login screen");
        }
    }

    public interface Listener {
        void showHomeScreen();

        void handleError(String title, String message);
    }
}
