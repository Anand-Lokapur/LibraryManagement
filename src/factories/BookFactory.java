package factories;

import Entities.Book;

import java.util.UUID;
import java.util.logging.Logger;

public class BookFactory {

    private static final Logger logger = Logger.getLogger(BookFactory.class.getName());

    private BookFactory() {}

    public static Book create(String isbn, String title, String author,
                              int publicationYear, String genre) {
        isbn   = isbn.trim();
        title  = title.trim();
        author = author.trim();
        genre  = (genre == null || genre.isBlank()) ? "General" : genre.trim();

        Book book = new Book(isbn, title, author, publicationYear, genre);
        logger.fine(String.format("[BookFactory] Created: %s", book));
        return book;
    }

    public static Book createWithAutoIsbn(String title, String author,
                                          int publicationYear, String genre) {
        String isbn = "AUTO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return create(isbn, title, author, publicationYear, genre);
    }
}
