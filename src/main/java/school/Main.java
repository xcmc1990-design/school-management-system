package school;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import school.console.ConsoleIO;
import school.exceptions.DataAccessException;
import school.jdbc.Database;
import school.jdbc.DatabaseConfig;
import school.jdbc.JdbcStorage;
import school.repositories.Storage;

/** Starts with PostgreSQL. The "--memory" argument starts without a database. */
public class Main {
    private static final Path CONFIG_FILE = Path.of("db.properties");

    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO(new Scanner(System.in), System.out);
        try {
            if (List.of(args).contains("--memory")) {
                new SchoolApplication(io, Storage.inMemory()).run();
            } else {
                runWithDatabase(io);
            }
        } catch (NoSuchElementException inputEnded) {
            io.print("\nInput closed.");
        } catch (IOException | DataAccessException exception) {
            io.print(exception.getMessage());
        }
    }

    private static void runWithDatabase(ConsoleIO io) throws IOException {
        if (Files.notExists(CONFIG_FILE)) {
            io.print("db.properties was not found in " + Path.of("").toAbsolutePath());
            io.print("Copy db.properties.example to db.properties and enter your password,");
            io.print("or start with --memory to run without a database.");
            return;
        }
        try (Database database = new Database(DatabaseConfig.load(CONFIG_FILE))) {
            database.createTables();
            io.print("Connected to PostgreSQL.");
            new SchoolApplication(io, JdbcStorage.create(database)).run();
        }
    }
}
