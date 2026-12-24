package school.exceptions;

/** Thrown when an entity with the requested id does not exist. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String entityName, int id) {
        super(entityName + " with id " + id + " was not found");
    }
}
