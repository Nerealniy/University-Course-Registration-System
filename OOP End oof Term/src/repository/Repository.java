
package repository;

import interfaces.Identifiable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Repository<T extends Identifiable> {
    private final Map<String, T> storage;

    public Repository() {
        this.storage = new LinkedHashMap<>();
    }

    public void add(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        String id = item.getId();

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Item ID cannot be null or blank.");
        }

        if (storage.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Item with ID '" + id + "' already exists."
            );
        }

        storage.put(id, item);
    }

    public Optional<T> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id.trim()));
    }

    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    public boolean remove(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return storage.remove(id.trim()) != null;
    }

    public boolean existsById(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return storage.containsKey(id.trim());
    }

    public int count() {
        return storage.size();
    }
}
