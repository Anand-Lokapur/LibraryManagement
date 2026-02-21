package repositories;

import Entities.LendingRecord;
import java.util.*;
import java.util.stream.Collectors;

public class InMemoryLendingRepository implements LendingRepository {

    private final Map<String, LendingRecord> store = new HashMap<>();

    @Override
    public void save(LendingRecord record) {
        store.put(record.getRecordId(), record);
    }

    @Override
    public Optional<LendingRecord> findActiveByIsbn(String isbn) {
        return store.values().stream()
                .filter(r -> r.getIsbn().equals(isbn) && !r.isReturned())
                .findFirst();
    }

    @Override
    public List<LendingRecord> findByPatron(String patronId) {
        return store.values().stream()
                .filter(r -> r.getPatronId().equals(patronId))
                .collect(Collectors.toList());
    }

    @Override
    public List<LendingRecord> findAll() {
        return new ArrayList<>(store.values());
    }
}
