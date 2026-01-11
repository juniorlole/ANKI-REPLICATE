package interfaces.auth;

public interface LoginController {
    void onLogin(String username, String password);

    void onSignup(String username, String password);

    void onForgotPassword();
}
