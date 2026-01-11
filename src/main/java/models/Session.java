package models;

import models.db.Database;
import models.dto.User;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Session is a singleton class that holds the current user, and the database object,
 * and some global state to be shared across the application.
 */
public final class Session {
    private static Session instance;
    private static boolean isTestingMode = false;
    private final Database db;
    private User user;

    /**
     * Private constructor to prevent instantiation.
     * Initializes the database object.
     */
    private Session() throws SQLException, IOException, ClassNotFoundException {
        this.db = new Database(Session.isTestingMode ? "test" : "database");
        this.db.init();
    }

    /**
     * Returns the singleton instance of the Session class.
     */
    public static Session getInstance() throws SQLException, IOException, ClassNotFoundException {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public static void setIsTestingMode(boolean isTestingMode) {
        Session.isTestingMode = isTestingMode;
    }

    public Database getDb() {
        return db;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
