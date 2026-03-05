package strategies;

import Entities.Book;
import Entities.BookStatus;
import Entities.Patron;

import java.util.*;
import java.util.stream.Collectors;

public class PopularityStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, int limit) {
        Set<String> alreadyBorrowed = new HashSet<>(patron.getBorrowingHistory());

        return allBooks.stream()
                .filter(b -> !alreadyBorrowed.contains(b.getIsbn()))
                .filter(b -> b.getStatus() == BookStatus.AVAILABLE)
                .sorted(Comparator.comparingInt(Book::getBorrowCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
}
