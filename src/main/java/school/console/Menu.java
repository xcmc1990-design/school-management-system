package school.console;

import java.util.List;

import school.exceptions.BusinessRuleException;
import school.exceptions.NotFoundException;

/** A numbered menu that stays open until the user chooses 0. */
public class Menu {
    private final String title;
    private final String exitLabel;
    private final List<MenuItem> items;
    private final ConsoleIO io;

    public Menu(String title, String exitLabel, List<MenuItem> items, ConsoleIO io) {
        this.title = title;
        this.exitLabel = exitLabel;
        this.items = List.copyOf(items);
        this.io = io;
    }

    public void run() {
        while (true) {
            show();
            int choice = io.readInt("Choose an action", 0, items.size());
            if (choice == 0) {
                return;
            }
            try {
                items.get(choice - 1).action().run();
            } catch (NotFoundException | BusinessRuleException exception) {
                io.print("Error: " + exception.getMessage());
            }
        }
    }

    private void show() {
        io.print("\n=== " + title + " ===");
        for (int i = 0; i < items.size(); i++) {
            io.print((i + 1) + ". " + items.get(i).label());
        }
        io.print("0. " + exitLabel);
    }
}
