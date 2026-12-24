package school.jdbc;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Address, user and password of the database, read from a file outside of Git. */
public record DatabaseConfig(String url, String user, String password) {

    public static DatabaseConfig load(Path file) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return new DatabaseConfig(
                require(properties, "db.url", file),
                require(properties, "db.user", file),
                require(properties, "db.password", file));
    }

    private static String require(Properties properties, String key, Path file)
            throws IOException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IOException(key + " is missing in " + file);
        }
        return value.trim();
    }

    /** Hides the password, so it never appears in logs. */
    @Override
    public String toString() {
        return "DatabaseConfig[url=" + url + ", user=" + user + "]";
    }
}
