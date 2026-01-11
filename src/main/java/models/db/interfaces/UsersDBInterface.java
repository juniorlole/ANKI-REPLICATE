package models.db.interfaces;

import models.exceptions.UsernameAlreadyTaken;

import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;

public interface UsersDBInterface {
    String byteArrayToBase64(byte[] byteArray);

    byte[] base64ToByteArray(String base64);

    byte[] hashPassword(String password, byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException;

    byte[] genSalt();

    void addUser(String username, String password) throws NoSuchAlgorithmException, InvalidKeySpecException, SQLException, ClassNotFoundException, UsernameAlreadyTaken;

    boolean doesUserExist(String username, String password) throws SQLException, ClassNotFoundException, UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeySpecException;

    boolean resetPasswordAuth(String username, String newPassword) throws SQLException, ClassNotFoundException, NoSuchAlgorithmException, InvalidKeySpecException;

    int getUserIdByUsername(String username) throws SQLException, ClassNotFoundException;
}
