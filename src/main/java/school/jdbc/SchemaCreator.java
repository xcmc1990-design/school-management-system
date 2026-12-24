package school.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import school.exceptions.DataAccessException;

/** Creates the tables that do not exist yet. */
public final class SchemaCreator {
    private static final String SCHEMA_FILE = "/schema.sql";

    private SchemaCreator() {
    }

    public static void createTables(Connection connection) {
        try (InputStream script = SchemaCreator.class.getResourceAsStream(SCHEMA_FILE);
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
}
