package services;

import Entities.*;
import observers.LibraryEventObserver;
import repositories.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public class LendingService {

    private static final Logger logger = Logger.getLogger(LendingService.class.getName());

    private final BookRepository        bookRepository;
    private final PatronRepository      patronRepository;
    private final LendingRepository     lendingRepository;
    private final ReservationRepository reservationRepository;
    private final List<LibraryEventObserver> observers = new ArrayList<>();

    public LendingService(BookRepository bookRepository,
                          PatronRepository patronRepository,
                          LendingRepository lendingRepository,
                          ReservationRepository reservationRepository) {
        this.bookRepository        = bookRepository;
        this.patronRepository      = patronRepository;
        this.lendingRepository     = lendingRepository;
        this.reservationRepository = reservationRepository;
    }

    public void addObserver(LibraryEventObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(LibraryEventObserver observer) {
        observers.remove(observer);
    }

    public LendingRecord checkoutBook(String isbn, String patronId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + isbn));

        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException("Patron not found: " + patronId));

        if (book.getStatus() == BookStatus.BORROWED) {
            throw new IllegalStateException(
                    String.format("Book '%s' is currently borrowed by someone else.", book.getTitle()));
        }

        if (book.getStatus() == BookStatus.RESERVED) {
            boolean hasReservation = reservationRepository.findNextPendingByIsbn(isbn)
                    .map(r -> r.getPatronId().equals(patronId))
                    .orElse(false);
            if (!hasReservation) {
                throw new IllegalStateException(
                        String.format("Book '%s' is reserved for another patron.", book.getTitle()));
            }
            reservationRepository.findNextPendingByIsbn(isbn)
                    .ifPresent(r -> {
                        r.setStatus(Reservation.ReservationStatus.FULFILLED);
                        reservationRepository.save(r);
                    });
        }

        String recordId = "LR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LendingRecord record = new LendingRecord(recordId, isbn, patronId, book.getBranchId());

        book.setStatus(BookStatus.BORROWED);
        book.incrementBorrowCount();
        patron.addCurrentBorrow(isbn);

        bookRepository.save(book);
        patronRepository.save(patron);
        lendingRepository.save(record);

        logger.info(String.format("Checkout: patron '%s' checked out '%s'", patron.getName(), book.getTitle()));

        for (LibraryEventObserver obs : observers) {
            obs.onBookCheckedOut(book, patron);
        }

        return record;
    }

    public LendingRecord returnBook(String isbn, String patronId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + isbn));

        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException("Patron not found: " + patronId));

        LendingRecord record = lendingRepository.findActiveByIsbn(isbn)
                .orElseThrow(() -> new IllegalStateException("No active lending record found for ISBN: " + isbn));

        if (!record.getPatronId().equals(patronId)) {
            throw new IllegalStateException("This book was not borrowed by patron: " + patronId);
        }

        record.markReturned();
        patron.removeCurrentBorrow(isbn);
        patronRepository.save(patron);
        lendingRepository.save(record);

        logger.info(String.format("Return: patron '%s' returned '%s'", patron.getName(), book.getTitle()));

        for (LibraryEventObserver obs : observers) {
            obs.onBookReturned(book, patron);
        }

        reservationRepository.findNextPendingByIsbn(isbn).ifPresentOrElse(reservation -> {
            book.setStatus(BookStatus.RESERVED);
            bookRepository.save(book);

            patronRepository.findById(reservation.getPatronId()).ifPresent(waitingPatron -> {
                logger.info(String.format("Reservation fulfilled: notifying '%s' for book '%s'",
                        waitingPatron.getName(), book.getTitle()));
                for (LibraryEventObserver obs : observers) {
                    obs.onBookAvailable(book, waitingPatron);
                }
            });
        }, () -> {
            book.setStatus(BookStatus.AVAILABLE);
            bookRepository.save(book);
        });

        return record;
    }

    public List<LendingRecord> getAllLendingRecords() {
        return lendingRepository.findAll();
    }

    public List<LendingRecord> getLendingHistoryForPatron(String patronId) {
        return lendingRepository.findByPatron(patronId);
    }
}
