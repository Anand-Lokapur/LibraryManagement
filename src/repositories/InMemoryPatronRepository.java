package repositories;

import Entities.Patron;
import java.util.*;

public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> store = new HashMap<>();

    @Override
    public void save(Patron patron) {
        store.put(patron.getPatronId(), patron);
    }

    @Override
    public void delete(String patronId) {
        store.remove(patronId);
    }

    @Override
    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(store.get(patronId));
    }

    @Override
    public List<Patron> findAll() {
        return new ArrayList<>(store.values());
    }
}
