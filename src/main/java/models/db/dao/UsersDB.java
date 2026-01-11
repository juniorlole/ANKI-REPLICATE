package models.db.dao;

import models.db.Database;
import models.db.interfaces.UsersDBInterface;
import models.exceptions.UsernameAlreadyTaken;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Base64;

public class UsersDB implements UsersDBInterface {
    Database db;

    public UsersDB(Database db) {
        this.db = db;
    }

    public String byteArrayToBase64(byte[] byteArray) {
        return Base64.getEncoder().encodeToString(byteArray);
    }

    public byte[] base64ToByteArray(String base64) {
        return Base64.getDecoder().decode(base64.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * hash the plaintext pwd using the salt
     *
     * @param password
     * @param salt
     */
    public byte[] hashPassword(String password, byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 128);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
        return factory.generateSecret(spec).getEncoded();
    }

    /**
     * returns a random salt
     */
    public byte[] genSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    /**
     * given a plain text pwd, returns true if the hash of it using the salt match the hash in the database
     *
     * @param password     - the raw password
     * @param passwordHash - the hashed password
     * @param salt         - the salt used to hash the password
     * @throws UnsupportedEncodingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeySpecException
     */
    private boolean samePassword(String password, String passwordHash, String salt) throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeySpecException {
        byte[] password2HashBytes = hashPassword(password, base64ToByteArray(salt));
        byte[] password1HashBytes = base64ToByteArray(passwordHash);
        return Arrays.equals(password1HashBytes, password2HashBytes);
    }

    /**
     * create a new user in the database
     *
     * @param username
     * @param password
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeySpecException
     * @throws SQLException
     * @throws ClassNotFoundException
     * @throws UsernameAlreadyTaken
     */
    public void addUser(String username, String password) throws NoSuchAlgorithmException, InvalidKeySpecException, SQLException, ClassNotFoundException, UsernameAlreadyTaken {
        try {
            byte[] salt = genSalt();
            byte[] passwdHash = hashPassword(password, salt);
            // Connect
            try (Connection c = db.createConnection();
                 PreparedStatement s = c.prepareStatement("INSERT INTO Users (username, password, salt) VALUES (?, ?, ?)")) {

                // Add values to statement
                s.setString(1, username);
                s.setString(2, byteArrayToBase64(passwdHash));
                s.setString(3, byteArrayToBase64(salt));
                s.execute();
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 19 && e.getMessage().toLowerCase().contains("unique constraint failed: users.username")) { // SQLITE_CONSTRAINT error
                throw new UsernameAlreadyTaken();
            } else {
                throw e;
            }
        }
    }

    /**
     * returns true if a user with the given username and pwd exists in the database
     *
     * @param username the username entered by the user
     * @param password the password entered by the user
     * @return true if the username and the password correspond
     */
    @Override
    public boolean doesUserExist(String username, String password) throws SQLException, ClassNotFoundException, UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeySpecException {
        // Check for invalid input
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password must not be null or empty");
        }

        try (Connection c = db.createConnection();
             // Retrieve password and salt of the user
             PreparedStatement s = c.prepareStatement("SELECT password, salt FROM Users WHERE username=?")) {

            s.setString(1, username);
            try (ResultSet r = s.executeQuery()) {
                boolean usernameExists = r.next();
                if (!usernameExists) return false;

                String storedPassword = r.getString("password");
                String storedSalt = r.getString("salt");
                return samePassword(password, storedPassword, storedSalt);
            }
        }
    }

    /**
     * Reset the password (for an authenticated user)
     *
     * @param username    the username of the user that change the password
     * @param newPassword the new password
     */
    @Override
    public boolean resetPasswordAuth(String username, String newPassword) throws SQLException, ClassNotFoundException, NoSuchAlgorithmException, InvalidKeySpecException {
        // Check invalid inputs
        if (username == null || username.isEmpty() || newPassword == null || newPassword.isEmpty()) {
            throw new IllegalArgumentException("Username and new password must not be null or empty");
        }

        try (Connection c = db.createConnection();
             // Set the statement to update the password
             PreparedStatement s = c.prepareStatement("UPDATE Users SET password=?, salt=? WHERE username=?")) {

            byte[] salt = genSalt();
            byte[] passwdHash = hashPassword(newPassword, salt);

            s.setString(1, byteArrayToBase64(passwdHash));
            s.setString(2, byteArrayToBase64(salt));
            s.setString(3, username);

            int rowsUpdated = s.executeUpdate();

            // If there is 1 row that has been updated
            return rowsUpdated == 1;
        }
    }

    /**
     * give a userName, returns the userId if it exists
     *
     * @param username
     * @return
     */
    @Override
    public int getUserIdByUsername(String username) throws SQLException, ClassNotFoundException {
        // Check for invalid input
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username must not be null or empty");
        }
        try (Connection c = db.createConnection();
             // Retrieve password and salt of the user
             PreparedStatement s = c.prepareStatement("SELECT id FROM Users WHERE username=?")) {

            s.setString(1, username);
            try (ResultSet r = s.executeQuery()) {
                boolean userExists = r.next();
                return userExists ? r.getInt("id") : -1;
            }
        }
    }
}
