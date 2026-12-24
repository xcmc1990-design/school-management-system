package school.web.json;

/** Thrown when text is not the JSON that the parser expects. */
public class JsonException extends RuntimeException {
    public JsonException(String message) {
        super(message);
    }
}
