package school;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import school.console.ConsoleIO;
import school.repositories.Storage;

/** Runs the whole application with typed input. */
class SchoolApplicationTest {

    private String run(String... lines) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        ConsoleIO io = new ConsoleIO(new Scanner(String.join("\n", lines)), out);
        new SchoolApplication(io, Storage.inMemory()).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void createsStudentAfterInvalidInput() {
        String output = run("1", "3", "123", "Asha", "Nur", "abc", "10", "0", "0");
        assertTrue(output.contains("Please use letters only"));
        assertTrue(output.contains("Please enter a whole number from 1 to 12."));
        assertTrue(output.contains("Student created: #11 Asha Nur (grade 10)"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void errorsReturnToMenu() {
        String output = run("1", "2", "999", "0", "2", "5", "1", "0", "0");
        assertTrue(output.contains("Error: Student with id 999 was not found"));
        assertTrue(output.contains("still teaches a course"));
        assertTrue(output.contains("Goodbye!"));
    }
}
