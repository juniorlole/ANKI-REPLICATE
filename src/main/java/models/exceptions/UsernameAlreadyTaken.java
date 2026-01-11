package models.exceptions;

// Custom exception to throw when username is already taken
public class UsernameAlreadyTaken extends Exception {
    public UsernameAlreadyTaken() {
        super("Username already taken");
    }
}
