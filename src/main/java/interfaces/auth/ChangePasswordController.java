package interfaces.auth;

public interface ChangePasswordController {
    void onChangePasswordCancel();

    void onChangePassword(String username, String password);
}
