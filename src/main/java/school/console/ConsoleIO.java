package school.console;

import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import school.validation.InputRules;

/** Reads validated input and prints text. Repeats a question until the answer is valid. */
public class ConsoleIO {
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleIO(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    public void print(String text) {
        out.println(text);
    }

    public <T> void printList(String title, List<T> items) {
        out.println();
        out.println(title);
        if (items.isEmpty()) {
            out.println("  (empty)");
        }
        items.forEach(item -> out.println("  " + item));
    }

    public String readName(String prompt) {
        while (true) {
            String value = readLine(prompt + " (letters only): ");
            if (InputRules.isName(value)) {
                return value;
            }
            out.println("Please use letters only, up to " + InputRules.MAX_TEXT_LENGTH + " characters.");
        }
    }

    public String readText(String prompt) {
        while (true) {
            String value = readLine(prompt + ": ");
            if (InputRules.isText(value)) {
                return value;
            }
            out.println("Please enter 1 to " + InputRules.MAX_TEXT_LENGTH + " characters.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt + " (" + min + "-" + max + "): ");
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
                // The message below explains what to enter.
            }
            out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    public int readId(String entityName) {
        while (true) {
            String value = readLine(entityName + " id: ");
            try {
                int id = Integer.parseInt(value);
                if (id > 0) {
                    return id;
                }
            } catch (NumberFormatException ignored) {
                // The message below explains what to enter.
            }
            out.println("Please enter a positive whole number.");
        }
    }

    /** @throws NoSuchElementException when the input stream has ended */
    private String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        return scanner.nextLine().trim();
    }
}
