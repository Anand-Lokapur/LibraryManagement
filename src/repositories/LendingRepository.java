package repositories;

import Entities.LendingRecord;
import java.util.List;
import java.util.Optional;

public interface LendingRepository {
    void save(LendingRecord record);
    Optional<LendingRecord> findActiveByIsbn(String isbn);
    List<LendingRecord> findByPatron(String patronId);
    List<LendingRecord> findAll();
}
