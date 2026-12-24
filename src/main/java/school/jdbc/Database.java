package school.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import school.exceptions.DataAccessException;

/** Holds the single connection that the console application uses until it exits. */
public class Database implements ConnectionSource, AutoCloseable {
    private final Connection connection;

    public Database(DatabaseConfig config) {
        try {
            connection = DriverManager.getConnection(
                    config.url(), config.user(), config.password());
        } catch (SQLException exception) {
            throw new DataAccessException(
                    "Cannot connect to the database: " + exception.getMessage(), exception);
        }
    }

    @Override
    public Connection getConnection() {
        return connection;
    }

    /** Creates the tables that do not exist yet. */
    public void createTables() {
        SchemaCreator.createTables(connection);
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException exception) {
            throw new DataAccessException(
                    "Cannot close the connection: " + exception.getMessage(), exception);
        }
    }
}
