package Entities;

import java.util.Objects;

public class Book {

    private final String isbn;
    private String title;
    private String author;
    private int publicationYear;
    private String genre;
    private BookStatus status;
    private String branchId;
    private int borrowCount;

    public Book(String isbn, String title, String author, int publicationYear, String genre) {
        if (isbn == null || isbn.isBlank())   throw new IllegalArgumentException("ISBN cannot be blank");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be blank");
        this.isbn            = isbn;
        this.title           = title;
        this.author          = author;
        this.publicationYear = publicationYear;
        this.genre           = genre;
        this.status          = BookStatus.AVAILABLE;
        this.borrowCount     = 0;
    }

    public String     getIsbn()            { return isbn; }
    public String     getTitle()           { return title; }
    public String     getAuthor()          { return author; }
    public int        getPublicationYear() { return publicationYear; }
    public String     getGenre()           { return genre; }
    public BookStatus getStatus()          { return status; }
    public String     getBranchId()        { return branchId; }
    public int        getBorrowCount()     { return borrowCount; }

    public void setTitle(String title)                   { this.title           = title; }
    public void setAuthor(String author)                 { this.author          = author; }
    public void setPublicationYear(int publicationYear)  { this.publicationYear = publicationYear; }
    public void setGenre(String genre)                   { this.genre           = genre; }
    public void setStatus(BookStatus status)             { this.status          = status; }
    public void setBranchId(String branchId)             { this.branchId        = branchId; }
    public void incrementBorrowCount()                   { this.borrowCount++; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        return isbn.equals(((Book) o).isbn);
    }

    @Override
    public int hashCode() { return Objects.hash(isbn); }

    @Override
    public String toString() {
        return String.format("Book{isbn='%s', title='%s', author='%s', year=%d, genre='%s', status=%s, branch='%s'}",
                isbn, title, author, publicationYear, genre, status, branchId);
    }
}
