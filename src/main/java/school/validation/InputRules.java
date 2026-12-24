package school.validation;

/** Limits for entered data. The console and the web version use the same rules. */
public final class InputRules {
    public static final int MAX_TEXT_LENGTH = 50;
    public static final int MIN_GRADE_LEVEL = 1;
    public static final int MAX_GRADE_LEVEL = 12;
    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 100;

    private static final String NAME_PATTERN = "\\p{L}[\\p{L} '\\-]*";

    private InputRules() {
    }

    /** Letters, spaces, hyphens and apostrophes only. */
    public static boolean isName(String value) {
        return value.length() <= MAX_TEXT_LENGTH && value.matches(NAME_PATTERN);
    }

    public static boolean isText(String value) {
        return !value.isBlank() && value.length() <= MAX_TEXT_LENGTH;
    }
}
