package school.exceptions;

/** Thrown when the database cannot be reached or refuses a query. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
