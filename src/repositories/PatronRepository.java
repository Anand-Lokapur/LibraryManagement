package repositories;

import Entities.Patron;
import java.util.List;
import java.util.Optional;

public interface PatronRepository {
    void save(Patron patron);
    void delete(String patronId);
    Optional<Patron> findById(String patronId);
    List<Patron> findAll();
}
