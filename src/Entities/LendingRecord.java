package Entities;

import java.time.LocalDate;

public class LendingRecord {

    private final String recordId;
    private final String isbn;
    private final String patronId;
    private final LocalDate checkoutDate;
    private LocalDate returnDate;
    private final String branchId;

    public LendingRecord(String recordId, String isbn, String patronId, String branchId) {
        this.recordId     = recordId;
        this.isbn         = isbn;
        this.patronId     = patronId;
        this.branchId     = branchId;
        this.checkoutDate = LocalDate.now();
    }

    public String    getRecordId()     { return recordId; }
    public String    getIsbn()         { return isbn; }
    public String    getPatronId()     { return patronId; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getReturnDate()   { return returnDate; }
    public String    getBranchId()     { return branchId; }
    public boolean   isReturned()      { return returnDate != null; }

    public void markReturned() { this.returnDate = LocalDate.now(); }

    @Override
    public String toString() {
        return String.format("LendingRecord{id='%s', isbn='%s', patron='%s', checkout=%s, returned=%s}",
                recordId, isbn, patronId, checkoutDate, returnDate != null ? returnDate : "not yet");
    }
}
