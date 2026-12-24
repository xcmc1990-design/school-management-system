package school;

import java.util.NoSuchElementException;
import java.util.Scanner;

import school.console.ConsoleIO;

public class Main {
    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO(new Scanner(System.in), System.out);
        try {
            new SchoolApplication(io).run();
        } catch (NoSuchElementException inputEnded) {
            io.print("\nInput closed.");
        }
    }
}
