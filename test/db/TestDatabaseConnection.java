package db;

import models.db.Database;

import java.sql.*;

public class TestDatabaseConnection {

    public Connection c;
    public Database db;

    public void beforeEach() throws SQLException, ClassNotFoundException {
        Class.forName("org.sqlite.JDBC");
        this.c = DriverManager.getConnection("jdbc:sqlite:test.db");

        // Deleting data from test database potentially left by previous tests
        deleteTestDatabase();

        // Creating models.Database.Database object
        this.db = new Database("test");
    }

    public void afterEach() throws SQLException {
        deleteTestDatabase();
        this.c.close();
    }

    private void deleteTestDatabase() throws SQLException {
        Statement statement = this.c.createStatement();
        ResultSet result = statement.executeQuery("SELECT name FROM sqlite_master where type LIKE 'table' AND not name LIKE 'sqlite_sequence';");

        String dropQuery = "";
        while (result.next()) {
            dropQuery += "DROP TABLE `" + result.getString("name") + "`; ";
        }

        statement.executeUpdate(dropQuery);
        result.close();
    }
}
