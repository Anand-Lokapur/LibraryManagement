package strategies;

import Entities.Book;
import Entities.Patron;
import java.util.List;

public interface RecommendationStrategy {
    List<Book> recommend(Patron patron, List<Book> allBooks, int limit);
}
