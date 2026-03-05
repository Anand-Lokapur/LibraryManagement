package Entities;

import java.time.LocalDate;

public class Reservation {

    public enum ReservationStatus { PENDING, FULFILLED, CANCELLED }

    private final String reservationId;
    private final String isbn;
    private final String patronId;
    private final LocalDate reservationDate;
    private ReservationStatus status;

    public Reservation(String reservationId, String isbn, String patronId) {
        this.reservationId   = reservationId;
        this.isbn            = isbn;
        this.patronId        = patronId;
        this.reservationDate = LocalDate.now();
        this.status          = ReservationStatus.PENDING;
    }

    public String            getReservationId()   { return reservationId; }
    public String            getIsbn()            { return isbn; }
    public String            getPatronId()        { return patronId; }
    public LocalDate         getReservationDate() { return reservationDate; }
    public ReservationStatus getStatus()          { return status; }

    public void setStatus(ReservationStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Reservation{id='%s', isbn='%s', patron='%s', date=%s, status=%s}",
                reservationId, isbn, patronId, reservationDate, status);
    }
}
