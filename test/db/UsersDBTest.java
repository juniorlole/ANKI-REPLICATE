package db;

import models.db.dao.UsersDB;
import models.db.interfaces.UsersDBInterface;
import models.exceptions.UsernameAlreadyTaken;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class UsersDBTest extends DatabaseTest {
    UsersDBInterface usersDB;

    @Override
    @BeforeEach
    public void beforeEach() throws SQLException, IOException, ClassNotFoundException {
        super.beforeEach();
        usersDB = new UsersDB(testDBConn.db);
    }

    @Test
    void addUser() throws SQLException, ClassNotFoundException, UsernameAlreadyTaken, NoSuchAlgorithmException, InvalidKeySpecException {

        // Add users
        usersDB.addUser("testUser", "password");

        // Check if database contains the correct tables
        Statement s = testDBConn.c.createStatement();
        ResultSet r = s.executeQuery("SELECT * FROM Users WHERE id = 2;");

        assertTrue(r.next()); // Should contain only one user

        Assertions.assertEquals(2, r.getInt("id"), "Incorrect user id incrementation!");
        Assertions.assertEquals("testUser", r.getString("username"), "Username was not saved correctly!");
        Assertions.assertNotNull(r.getString("password"), "Password hash wasn't saved!");
        Assertions.assertNotEquals("password", r.getString("password"), "Password was saved in plain text!");
        Assertions.assertNotNull(r.getString("salt"), "Salt wasn't saved!");

        assertFalse(r.next()); // Should contain only one user

        r.close();
        s.close();
    }

    @Test
    void authenticate() throws SQLException, IOException, ClassNotFoundException, UsernameAlreadyTaken, NoSuchAlgorithmException, InvalidKeySpecException {
        // Add user
        usersDB.addUser("testUser", "password");
        // Check with a correct username and password
        assertTrue(usersDB.doesUserExist("testUser", "password"));
        // Check with a wrong password
        assertFalse(usersDB.doesUserExist("testUser", "wrongpass"));
        // Check with a wrong username
        assertFalse(usersDB.doesUserExist("wrongUser", "password"));
        // Test with the username = null
        assertThrows(IllegalArgumentException.class, () -> usersDB.doesUserExist(null, "password"));
        // Test with a password = null
        assertThrows(IllegalArgumentException.class, () -> usersDB.doesUserExist("testUser", null));
        // Test with an empty username
        assertThrows(IllegalArgumentException.class, () -> usersDB.doesUserExist("", "password"));
        // Test with an empty password
        assertThrows(IllegalArgumentException.class, () -> usersDB.doesUserExist("testUser", ""));

    }

    @Test
    void resetPasswordValidInput() throws SQLException, IOException, ClassNotFoundException, UsernameAlreadyTaken, NoSuchAlgorithmException, InvalidKeySpecException {

        String username = "testUser";
        String password = "password";

        // Add user
        usersDB.addUser(username, password);

        // Test with a correct username and password
        String newPassword = "new_password";
        usersDB.resetPasswordAuth(username, newPassword);
        PreparedStatement s = testDBConn.c.prepareStatement("SELECT password,salt FROM Users WHERE username=?");
        s.setString(1, username);
        ResultSet r = s.executeQuery();

        // Test if there exists a result that correspond to the username
        assertTrue(r.next());

        // Compare the stored password with the expected password
        String storedPassword = r.getString("password");
        byte[] salt = usersDB.base64ToByteArray(r.getString("salt"));
        byte[] expectedHash = usersDB.hashPassword(newPassword, salt);
        String expectedPassword = usersDB.byteArrayToBase64(expectedHash);
        assertEquals(expectedPassword, storedPassword);

        r.close();
        s.close();
    }

    @Test
    void resetPasswordInvalidInput() throws SQLException, IOException, ClassNotFoundException, UsernameAlreadyTaken, NoSuchAlgorithmException, InvalidKeySpecException {
        String username = "testUser";
        String password = "password";
        // Add user
        usersDB.addUser(username, password);
        // Test with the username = null
        assertThrows(IllegalArgumentException.class, () -> {
            usersDB.resetPasswordAuth(null, "password");
        });
        // Test with a password = null
        assertThrows(IllegalArgumentException.class, () -> {
            usersDB.resetPasswordAuth("testUser", null);
        });
        // Test with an empty username
        assertThrows(IllegalArgumentException.class, () -> {
            usersDB.resetPasswordAuth("", "password");
        });
        // Test with an empty password
        assertThrows(IllegalArgumentException.class, () -> {
            usersDB.resetPasswordAuth("testUser", "");
        });
        // Test with a wrong username
        assertFalse(usersDB.resetPasswordAuth("wrongUser", "newPassword"));
    }
}
