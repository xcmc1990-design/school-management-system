package school.console;

/** One line of a menu and the action it runs. */
public record MenuItem(String label, Runnable action) {
}
