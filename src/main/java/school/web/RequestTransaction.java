package school.web;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import school.exceptions.DataAccessException;
import school.jdbc.ConnectionSource;
import school.jdbc.DatabaseConfig;

/**
 * Tomcat handles requests in many threads, so each request gets its own connection.
 * All changes of one request are saved together or not at all.
 */
public class RequestTransaction implements ConnectionSource {
    private final DatabaseConfig config;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public RequestTransaction(DatabaseConfig config) {
        this.config = config;
    }

    /** Opens the connection when the request needs it for the first time. */
    @Override
    public Connection getConnection() {
        Connection connection = current.get();
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(
                        config.url(), config.user(), config.password());
                current.set(connection);
                connection.setAutoCommit(false);
            } catch (SQLException exception) {
                throw new DataAccessException("Cannot connect to the database", exception);
            }
        }
        return connection;
    }

    public void commit() {
        Connection connection = current.get();
        if (connection != null) {
            try {
                connection.commit();
            } catch (SQLException exception) {
                throw new DataAccessException("Cannot save the changes", exception);
            }
        }
    }

    /** Closes the connection. PostgreSQL cancels every change that was not committed. */
    public void close() {
        Connection connection = current.get();
        current.remove();
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException exception) {
                throw new DataAccessException("Cannot close the connection", exception);
            }
        }
    }
}
