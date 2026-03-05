package Entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Patron {

    private final String patronId;
    private String name;
    private String email;
    private String phone;
    private final List<String> borrowingHistory;
    private final List<String> currentBorrows;

    public Patron(String patronId, String name, String email, String phone) {
        if (patronId == null || patronId.isBlank()) throw new IllegalArgumentException("Patron ID cannot be blank");
        if (name == null || name.isBlank())         throw new IllegalArgumentException("Name cannot be blank");
        this.patronId         = patronId;
        this.name             = name;
        this.email            = email;
        this.phone            = phone;
        this.borrowingHistory = new ArrayList<>();
        this.currentBorrows   = new ArrayList<>();
    }

    public String       getPatronId()         { return patronId; }
    public String       getName()             { return name; }
    public String       getEmail()            { return email; }
    public String       getPhone()            { return phone; }
    public List<String> getBorrowingHistory() { return Collections.unmodifiableList(borrowingHistory); }
    public List<String> getCurrentBorrows()   { return Collections.unmodifiableList(currentBorrows); }

    public void setName(String name)   { this.name  = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    public void addCurrentBorrow(String isbn) {
        currentBorrows.add(isbn);
        borrowingHistory.add(isbn);
    }

    public void removeCurrentBorrow(String isbn) {
        currentBorrows.remove(isbn);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron)) return false;
        return patronId.equals(((Patron) o).patronId);
    }

    @Override
    public int hashCode() { return Objects.hash(patronId); }

    @Override
    public String toString() {
        return String.format("Patron{id='%s', name='%s', email='%s', currentBorrows=%d}",
                patronId, name, email, currentBorrows.size());
    }
}
