package services;

import Entities.Book;
import Entities.Patron;
import repositories.BookRepository;
import repositories.PatronRepository;
import strategies.RecommendationStrategy;

import java.util.List;
import java.util.logging.Logger;

public class RecommendationService {

    private static final Logger logger = Logger.getLogger(RecommendationService.class.getName());

    private final BookRepository    bookRepository;
    private final PatronRepository  patronRepository;
    private       RecommendationStrategy strategy;

    public RecommendationService(BookRepository bookRepository,
                                 PatronRepository patronRepository,
                                 RecommendationStrategy strategy) {
        this.bookRepository  = bookRepository;
        this.patronRepository = patronRepository;
        this.strategy        = strategy;
    }

    public void setStrategy(RecommendationStrategy strategy) {
        this.strategy = strategy;
        logger.info("Recommendation strategy switched to: " + strategy.getClass().getSimpleName());
    }

    public List<Book> recommend(String patronId, int limit) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException("Patron not found: " + patronId));

        List<Book> allBooks = bookRepository.findAll();
        List<Book> recommendations = strategy.recommend(patron, allBooks, limit);

        logger.info(String.format("Generated %d recommendations for patron '%s' using %s",
                recommendations.size(), patron.getName(), strategy.getClass().getSimpleName()));

        return recommendations;
    }
}
