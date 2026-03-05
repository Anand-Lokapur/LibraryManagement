package repositories;

import Entities.Reservation;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository {
    void save(Reservation reservation);
    Optional<Reservation> findNextPendingByIsbn(String isbn);
    List<Reservation> findByPatron(String patronId);
    List<Reservation> findAll();
}
