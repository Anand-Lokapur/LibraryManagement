package services;

import Entities.Book;
import Entities.BookStatus;
import repositories.BookRepository;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class BookService {

    private static final Logger logger = Logger.getLogger(BookService.class.getName());

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void addBook(Book book) {
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Book with ISBN " + book.getIsbn() + " already exists.");
        }
        bookRepository.save(book);
        logger.info("Book added: " + book);
    }

    public void removeBook(String isbn) {
        Book book = findByIsbnOrThrow(isbn);
        if (book.getStatus() == BookStatus.BORROWED) {
            throw new IllegalStateException("Cannot remove a book that is currently borrowed.");
        }
        bookRepository.delete(isbn);
        logger.info("Book removed: ISBN=" + isbn);
    }

    public void updateBook(String isbn, String newTitle, String newAuthor,
                           int newYear, String newGenre) {
        Book book = findByIsbnOrThrow(isbn);
        if (newTitle  != null && !newTitle.isBlank())  book.setTitle(newTitle);
        if (newAuthor != null && !newAuthor.isBlank()) book.setAuthor(newAuthor);
        if (newYear   > 0)                             book.setPublicationYear(newYear);
        if (newGenre  != null && !newGenre.isBlank())  book.setGenre(newGenre);
        bookRepository.save(book);
        logger.info("Book updated: " + book);
    }

    public Optional<Book> searchByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitle(title);
    }

    public List<Book> searchByAuthor(String author) {
        return bookRepository.findByAuthor(author);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> getBooksByBranch(String branchId) {
        return bookRepository.findByBranch(branchId);
    }

    public long countAvailable() {
        return bookRepository.findAll().stream()
                .filter(b -> b.getStatus() == BookStatus.AVAILABLE).count();
    }

    public long countBorrowed() {
        return bookRepository.findAll().stream()
                .filter(b -> b.getStatus() == BookStatus.BORROWED).count();
    }

    public Book findByIsbnOrThrow(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: ISBN=" + isbn));
    }
}
