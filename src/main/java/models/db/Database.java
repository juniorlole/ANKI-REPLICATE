package models.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Info: https://www.tutorialspoint.com/sqlite/sqlite_java.htm

public class Database {
    private final String connectionString;
    
    public Database(String name) {
        this.connectionString = "jdbc:sqlite:" + name + ".db";
    }

    public Connection createConnection() throws SQLException, ClassNotFoundException {
        // Can't throw exception and leave connection open
        // Because the exception would have to occurred when opening the connection, in which case it failed
        // As a result we don't have an open connection
        Class.forName("org.sqlite.JDBC");
        return DriverManager.getConnection(connectionString);
    }

    /**
     * Initializes the tables following the schema.sql file
     *
     * @throws IOException
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public void init() throws IOException, SQLException, ClassNotFoundException {
        Path schemaPath = Path.of(this.getSchemaPath());
        String schemaStr = Files.readString(schemaPath);

        // Open connection and execute sql statements
        try (Connection c = createConnection();
             Statement s = c.createStatement()) {

            s.executeUpdate(schemaStr);
        }
    }

    private String getSchemaPath() {
        String OS = System.getProperty("os.name", "generic").toLowerCase();
        String rootPath = System.getProperty("user.dir");
        return OS.contains("win") ? rootPath + "\\databases\\schema.sql" : rootPath + "/databases/schema.sql";
    }
}