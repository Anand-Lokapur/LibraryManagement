package strategies;

import Entities.Book;
import Entities.BookStatus;
import Entities.Patron;

import java.util.*;
import java.util.stream.Collectors;

public class BorrowingHistoryStrategy implements RecommendationStrategy {

    private final Map<String, Book> isbnIndex;

    public BorrowingHistoryStrategy(List<Book> allBooks) {
        isbnIndex = new HashMap<>();
        allBooks.forEach(b -> isbnIndex.put(b.getIsbn(), b));
    }

    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, int limit) {
        Set<String> alreadyBorrowed = new HashSet<>(patron.getBorrowingHistory());

        Map<String, Long> genreFreq  = new HashMap<>();
        Map<String, Long> authorFreq = new HashMap<>();

        for (String isbn : patron.getBorrowingHistory()) {
            Book b = isbnIndex.get(isbn);
            if (b != null) {
                genreFreq.merge(b.getGenre(), 1L, Long::sum);
                authorFreq.merge(b.getAuthor(), 1L, Long::sum);
            }
        }

        if (genreFreq.isEmpty() && authorFreq.isEmpty()) {
            return allBooks.stream()
                    .filter(b -> !alreadyBorrowed.contains(b.getIsbn()))
                    .filter(b -> b.getStatus() == BookStatus.AVAILABLE)
                    .sorted(Comparator.comparingInt(Book::getBorrowCount).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        return allBooks.stream()
                .filter(b -> !alreadyBorrowed.contains(b.getIsbn()))
                .filter(b -> b.getStatus() == BookStatus.AVAILABLE)
                .sorted(Comparator.comparingLong((Book b) ->
                        genreFreq.getOrDefault(b.getGenre(), 0L)
                        + authorFreq.getOrDefault(b.getAuthor(), 0L)).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
}
