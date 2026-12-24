package school.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import school.exceptions.DataAccessException;

/** Holds the single connection that the console application uses until it exits. */
public class Database implements AutoCloseable {
    private static final String SCHEMA_FILE = "/schema.sql";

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

    public Connection getConnection() {
        return connection;
    }

    /** Creates the tables that do not exist yet. */
    public void createTables() {
        try (InputStream script = Database.class.getResourceAsStream(SCHEMA_FILE);
             Statement statement = connection.createStatement()) {
            if (script == null) {
                throw new IOException(SCHEMA_FILE + " was not found");
            }
            statement.execute(new String(script.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | SQLException exception) {
            throw new DataAccessException(
                    "Cannot create the tables: " + exception.getMessage(), exception);
        }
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
