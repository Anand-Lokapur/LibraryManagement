package observers;

import Entities.Book;
import Entities.Patron;

import java.util.logging.Logger;

public class EmailNotificationObserver implements LibraryEventObserver {

    private static final Logger logger = Logger.getLogger(EmailNotificationObserver.class.getName());

    @Override
    public void onBookAvailable(Book book, Patron patron) {
        logger.info(String.format("[EMAIL] To: %s — The book '%s' (ISBN: %s) you reserved is now available!",
                patron.getEmail(), book.getTitle(), book.getIsbn()));
    }

    @Override
    public void onBookCheckedOut(Book book, Patron patron) {
        logger.info(String.format("[EMAIL] To: %s — You have checked out '%s'. Happy reading!",
                patron.getEmail(), book.getTitle()));
    }

    @Override
    public void onBookReturned(Book book, Patron patron) {
        logger.info(String.format("[EMAIL] To: %s — Thank you for returning '%s'.",
                patron.getEmail(), book.getTitle()));
    }
}
