package school.jdbc;

import java.sql.Connection;

/** Gives repositories a connection. The console and the web version manage it differently. */
public interface ConnectionSource {
    Connection getConnection();
}
