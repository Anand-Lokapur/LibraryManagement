package repositories;

import Entities.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    void save(Book book);
    void delete(String isbn);
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByTitle(String title);
    List<Book> findByAuthor(String author);
    List<Book> findByBranch(String branchId);
    List<Book> findAll();
}
