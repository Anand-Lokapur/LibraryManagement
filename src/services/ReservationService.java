package services;

import Entities.*;
import repositories.BookRepository;
import repositories.PatronRepository;
import repositories.ReservationRepository;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public class ReservationService {

    private static final Logger logger = Logger.getLogger(ReservationService.class.getName());

    private final ReservationRepository reservationRepository;
    private final BookRepository        bookRepository;
    private final PatronRepository      patronRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              BookRepository bookRepository,
                              PatronRepository patronRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository        = bookRepository;
        this.patronRepository      = patronRepository;
    }

    public Reservation reserveBook(String isbn, String patronId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + isbn));

        patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException("Patron not found: " + patronId));

        if (book.getStatus() == BookStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "Book '" + book.getTitle() + "' is already available — just check it out!");
        }

        boolean alreadyReserved = reservationRepository.findAll().stream()
                .anyMatch(r -> r.getIsbn().equals(isbn)
                        && r.getPatronId().equals(patronId)
                        && r.getStatus() == Reservation.ReservationStatus.PENDING);
        if (alreadyReserved) {
            throw new IllegalStateException("Patron already has a pending reservation for ISBN: " + isbn);
        }

        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Reservation reservation = new Reservation(reservationId, isbn, patronId);
        reservationRepository.save(reservation);

        logger.info(String.format("Reservation created: patron '%s' reserved '%s'", patronId, isbn));
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        reservationRepository.findAll().stream()
                .filter(r -> r.getReservationId().equals(reservationId))
                .findFirst()
                .ifPresentOrElse(r -> {
                    if (r.getStatus() != Reservation.ReservationStatus.PENDING) {
                        throw new IllegalStateException("Reservation is not in PENDING state.");
                    }
                    r.setStatus(Reservation.ReservationStatus.CANCELLED);
                    reservationRepository.save(r);
                    logger.info("Reservation cancelled: " + reservationId);
                }, () -> {
                    throw new IllegalArgumentException("Reservation not found: " + reservationId);
                });
    }

    public List<Reservation> getReservationsForPatron(String patronId) {
        return reservationRepository.findByPatron(patronId);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
}
