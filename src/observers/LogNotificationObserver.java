package observers;

import Entities.Book;
import Entities.Patron;

import java.util.logging.Logger;

public class LogNotificationObserver implements LibraryEventObserver {

    private static final Logger logger = Logger.getLogger(LogNotificationObserver.class.getName());

    @Override
    public void onBookAvailable(Book book, Patron patron) {
        logger.info(String.format("[EVENT] Book available: '%s' (ISBN: %s) reserved by patron '%s'",
                book.getTitle(), book.getIsbn(), patron.getName()));
    }

    @Override
    public void onBookCheckedOut(Book book, Patron patron) {
        logger.info(String.format("[EVENT] Book checked out: '%s' (ISBN: %s) by patron '%s' (%s)",
                book.getTitle(), book.getIsbn(), patron.getName(), patron.getPatronId()));
    }

    @Override
    public void onBookReturned(Book book, Patron patron) {
        logger.info(String.format("[EVENT] Book returned: '%s' (ISBN: %s) by patron '%s' (%s)",
                book.getTitle(), book.getIsbn(), patron.getName(), patron.getPatronId()));
    }
}
