import Entities.*;
import factories.BookFactory;
import factories.PatronFactory;
import observers.EmailNotificationObserver;
import observers.LogNotificationObserver;
import repositories.*;
import services.*;
import strategies.BorrowingHistoryStrategy;
import strategies.PopularityStrategy;

import java.util.List;
import java.util.logging.*;

public class LibraryManagement {

    private static final Logger logger = Logger.getLogger(LibraryManagement.class.getName());

    public static void main(String[] args) {
        configureLogging();
        logger.info("=== Library Management System starting ===");

        BookRepository        bookRepo        = new InMemoryBookRepository();
        PatronRepository      patronRepo      = new InMemoryPatronRepository();
        LendingRepository     lendingRepo     = new InMemoryLendingRepository();
        ReservationRepository reservationRepo = new InMemoryReservationRepository();
        BranchRepository      branchRepo      = new InMemoryBranchRepository();

        BookService           bookService    = new BookService(bookRepo);
        PatronService         patronService  = new PatronService(patronRepo, lendingRepo);
        LendingService        lendingService = new LendingService(bookRepo, patronRepo, lendingRepo, reservationRepo);
        BranchService         branchService  = new BranchService(branchRepo, bookRepo);
        ReservationService    reservationService = new ReservationService(reservationRepo, bookRepo, patronRepo);
        RecommendationService recommendationService =
                new RecommendationService(bookRepo, patronRepo, new PopularityStrategy());

        lendingService.addObserver(new LogNotificationObserver());
        lendingService.addObserver(new EmailNotificationObserver());

        separator("BRANCH SETUP");
        branchService.addBranch(new Branch("B001", "Main Branch", "123 Library Ave"));
        branchService.addBranch(new Branch("B002", "East Branch", "45 East Street"));

        separator("BOOK MANAGEMENT");
        Book b1 = BookFactory.create("978-0-13-468599-1", "Clean Code",                        "Robert C. Martin", 2008, "Software Engineering");
        Book b2 = BookFactory.create("978-0-20-163361-5", "Design Patterns",                   "Gang of Four",     1994, "Software Engineering");
        Book b3 = BookFactory.create("978-0-13-235088-4", "The Pragmatic Programmer",          "Andrew Hunt",      1999, "Software Engineering");
        Book b4 = BookFactory.create("978-0-59-651798-1", "Head First Design Patterns",        "Eric Freeman",     2004, "Software Engineering");
        Book b5 = BookFactory.create("978-0-13-110362-7", "The C Programming Language",        "Brian Kernighan",  1988, "Programming");
        Book b6 = BookFactory.create("978-0-13-468428-4", "Refactoring",                       "Martin Fowler",    1999, "Software Engineering");

        List.of(b1, b2, b3, b4, b5, b6).forEach(bookService::addBook);

        branchService.assignBookToBranch(b1.getIsbn(), "B001");
        branchService.assignBookToBranch(b2.getIsbn(), "B001");
        branchService.assignBookToBranch(b3.getIsbn(), "B001");
        branchService.assignBookToBranch(b4.getIsbn(), "B002");
        branchService.assignBookToBranch(b5.getIsbn(), "B002");
        branchService.assignBookToBranch(b6.getIsbn(), "B002");

        bookService.updateBook(b6.getIsbn(), null, null, 1999, "Software Engineering");
        logger.info("Updated genre of '" + b6.getTitle() + "' to Software Engineering");

        separator("SEARCH");
        logger.info("Search by author 'Martin': "       + bookService.searchByAuthor("Martin"));
        logger.info("Search by title 'Clean Code': "    + bookService.searchByTitle("Clean Code"));
        logger.info("Search by ISBN: "                  + bookService.searchByIsbn(b3.getIsbn()));

        separator("PATRON MANAGEMENT");
        Patron alice = PatronFactory.createWithId("P001", "Anand", "anand@email.com", "555-0101");
        Patron bob   = PatronFactory.createWithId("P002", "Pawan", "pawan@email.com", "555-0102");
        Patron carol = PatronFactory.createWithId("P003", "Raj",   "raj@email.com",   "555-0103");
        List.of(alice, bob, carol).forEach(patronService::addPatron);

        patronService.updatePatron("P002", "Pawan Kumar", null, "555-9999");
        logger.info("All patrons: " + patronService.getAllPatrons());

        separator("LENDING - CHECKOUT");
        lendingService.checkoutBook(b1.getIsbn(), "P001");
        lendingService.checkoutBook(b2.getIsbn(), "P001");
        lendingService.checkoutBook(b3.getIsbn(), "P002");

        logger.info("Available books: " + bookService.countAvailable());
        logger.info("Borrowed books:  " + bookService.countBorrowed());

        try {
            lendingService.checkoutBook(b1.getIsbn(), "P003");
        } catch (IllegalStateException e) {
            logger.warning("Expected error: " + e.getMessage());
        }

        separator("RESERVATIONS");
        reservationService.reserveBook(b1.getIsbn(), "P002");
        reservationService.reserveBook(b1.getIsbn(), "P003");
        logger.info("Bob's reservations:   " + reservationService.getReservationsForPatron("P002"));
        logger.info("Raj's reservations:   " + reservationService.getReservationsForPatron("P003"));

        try {
            reservationService.reserveBook(b4.getIsbn(), "P001");
        } catch (IllegalStateException e) {
            logger.warning("Expected error: " + e.getMessage());
        }

        separator("LENDING - RETURN");
        lendingService.returnBook(b1.getIsbn(), "P001");
        logger.info("b1 status after return: " + bookService.searchByIsbn(b1.getIsbn()).map(Book::getStatus));

        lendingService.checkoutBook(b1.getIsbn(), "P002");
        lendingService.returnBook(b1.getIsbn(), "P002");

        separator("INTER-BRANCH TRANSFER");
        branchService.transferBook(b4.getIsbn(), "B002", "B001");
        logger.info("Books at Main Branch after transfer: " + branchService.getBooksAtBranch("B001"));

        separator("BORROWING HISTORY");
        logger.info("Anand's lending history: " + patronService.getBorrowingHistory("P001"));
        logger.info("Anand's borrowed ISBNs:  " + patronService.findByIdOrThrow("P001").getBorrowingHistory());

        separator("RECOMMENDATIONS");
        recommendationService.setStrategy(new BorrowingHistoryStrategy(bookService.getAllBooks()));
        List<Book> historyRecs = recommendationService.recommend("P001", 3);
        logger.info("Anand's history-based recommendations: " + historyRecs);

        recommendationService.setStrategy(new PopularityStrategy());
        List<Book> popularRecs = recommendationService.recommend("P003", 3);
        logger.info("Raj's popularity-based recommendations: " + popularRecs);

        separator("INVENTORY SUMMARY");
        logger.info("Total books:     " + bookService.getAllBooks().size());
        logger.info("Available books: " + bookService.countAvailable());
        logger.info("Borrowed books:  " + bookService.countBorrowed());
        logger.info("All lending records: " + lendingService.getAllLendingRecords());

        logger.info("=== Library Management System demo complete ===");
    }

    private static void configureLogging() {
        Logger rootLogger = Logger.getLogger("");
        rootLogger.setLevel(Level.ALL);

        for (Handler h : rootLogger.getHandlers()) rootLogger.removeHandler(h);

        StreamHandler sh = new StreamHandler(System.out, new SimpleFormatter() {
            private static final String FORMAT = "[%1$tT] [%2$-7s] %3$s%n";
            @Override
            public synchronized String format(LogRecord lr) {
                return String.format(FORMAT,
                        new java.util.Date(lr.getMillis()),
                        lr.getLevel().getLocalizedName(),
                        lr.getMessage());
            }
        }) {
            @Override
            public synchronized void publish(LogRecord lr) {
                super.publish(lr);
                flush();
            }
        };
        sh.setLevel(Level.ALL);
        rootLogger.addHandler(sh);
    }

    private static void separator(String section) {
        logger.info(String.format("%n─────────────────────────────────────────%n  %s%n─────────────────────────────────────────", section));
    }
}
