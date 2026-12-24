package school.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import school.models.Identifiable;

/** Keeps entities in an ArrayList. The id counter never reuses deleted ids. */
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private final List<T> items = new ArrayList<>();
    private int nextId = 1;

    @Override
    public T add(T entity) {
        entity.setId(nextId++);
        items.add(entity);
        return entity;
    }

    @Override
    public void update(T entity) {
        items.replaceAll(item -> item.getId() == entity.getId() ? entity : item);
    }

    @Override
    public Optional<T> findById(int id) {
        return items.stream().filter(item -> item.getId() == id).findFirst();
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items);
    }

    @Override
    public boolean deleteById(int id) {
        return items.removeIf(item -> item.getId() == id);
    }
}
