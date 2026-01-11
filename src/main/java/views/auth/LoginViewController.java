package views.auth;

import interfaces.auth.LoginController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class LoginViewController implements interfaces.auth.LoginViewController {
    @FXML
    TextField usernameTextField;
    @FXML
    TextField passwordTextField;

    private LoginController listener;

    public void handleSignupClick(ActionEvent actionEvent) {
        listener.onSignup(usernameTextField.getText(), passwordTextField.getText());
    }

    public void setListener(LoginController listener) {
        this.listener = listener;
    }

    public void handleForgotPasswordClick(ActionEvent actionEvent) {
        listener.onForgotPassword();
    }

    public void handleLoginClick(ActionEvent actionEvent) {
        listener.onLogin(usernameTextField.getText(), passwordTextField.getText());
    }
}
