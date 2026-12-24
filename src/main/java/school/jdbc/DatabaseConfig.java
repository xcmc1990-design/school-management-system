package school.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Address, user and password of the database, read from a file outside of Git. */
public record DatabaseConfig(String url, String user, String password) {

    public static DatabaseConfig load(Path file) throws IOException {
        try (InputStream input = Files.newInputStream(file)) {
            return load(input);
        }
    }

    public static DatabaseConfig load(InputStream input) throws IOException {
        Properties properties = new Properties();
        properties.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        return new DatabaseConfig(require(properties, "db.url"),
                require(properties, "db.user"), require(properties, "db.password"));
    }

    private static String require(Properties properties, String key) throws IOException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IOException(key + " is missing in db.properties");
        }
        return value.trim();
    }

    /** Hides the password, so it never appears in logs. */
    @Override
    public String toString() {
        return "DatabaseConfig[url=" + url + ", user=" + user + "]";
    }
}
