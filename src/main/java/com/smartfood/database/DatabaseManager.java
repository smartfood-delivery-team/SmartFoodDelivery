package com.smartfood.database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates connections to the SQLite database
 * with foreign key checks enabled.
 */
public class DatabaseManager {

    private final String url;

    /**
     * Creates a manager that uses the default database file data/smartfood.db.
     */
    public DatabaseManager() {
        this("jdbc:sqlite:data/smartfood.db");
    }

    /**
     * Creates a manager that uses the given JDBC URL.
     *
     * @param url JDBC connection URL, for example jdbc:sqlite:test.db
     */
    public DatabaseManager(String url) {
        this.url = url;
    }

    /**
     * Opens a new database connection with foreign keys enabled.
     *
     * @return an open connection that the caller must close
     * @throws SQLException if the connection cannot be opened
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(url);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }
}
