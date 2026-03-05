package observers;

import Entities.Book;
import Entities.Patron;

public interface LibraryEventObserver {
    void onBookAvailable(Book book, Patron patron);
    void onBookCheckedOut(Book book, Patron patron);
    void onBookReturned(Book book, Patron patron);
}
