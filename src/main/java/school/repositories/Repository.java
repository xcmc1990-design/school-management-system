package school.repositories;

import java.util.List;
import java.util.Optional;

import school.models.Identifiable;

/** Storage for one type of entity. Services depend on this interface only. */
public interface Repository<T extends Identifiable> {
    /** Stores a new entity and gives it an id. */
    T add(T entity);

    Optional<T> findById(int id);

    List<T> findAll();

    boolean deleteById(int id);
}
