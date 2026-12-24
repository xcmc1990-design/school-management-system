package school.exceptions;

/** Thrown when an operation would break one of the school's rules. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
