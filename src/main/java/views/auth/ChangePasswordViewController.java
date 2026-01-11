package views.auth;

import interfaces.auth.ChangePasswordController;
import javafx.event.ActionEvent;
import javafx.scene.control.TextField;

public class ChangePasswordViewController implements interfaces.auth.ChangePasswordViewController {
    public TextField pwdTextField;
    public TextField usernameTextField;

    private ChangePasswordController listener;

    public void setListener(ChangePasswordController listener) {
        this.listener = listener;
    }

    public void handleBackToLoginClick(ActionEvent actionEvent) {
        listener.onChangePasswordCancel();
    }

    public void handleChangePassword(ActionEvent actionEvent) {
        listener.onChangePassword(usernameTextField.getText(), pwdTextField.getText());
    }
}
