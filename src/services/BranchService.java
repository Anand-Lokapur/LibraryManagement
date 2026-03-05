package services;

import Entities.*;
import repositories.BookRepository;
import repositories.BranchRepository;

import java.util.List;
import java.util.logging.Logger;

public class BranchService {

    private static final Logger logger = Logger.getLogger(BranchService.class.getName());

    private final BranchRepository branchRepository;
    private final BookRepository   bookRepository;

    public BranchService(BranchRepository branchRepository, BookRepository bookRepository) {
        this.branchRepository = branchRepository;
        this.bookRepository   = bookRepository;
    }

    public void addBranch(Branch branch) {
        if (branchRepository.findById(branch.getBranchId()).isPresent()) {
            throw new IllegalArgumentException("Branch already exists: " + branch.getBranchId());
        }
        branchRepository.save(branch);
        logger.info("Branch added: " + branch);
    }

    public Branch findByIdOrThrow(String branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found: " + branchId));
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    public void assignBookToBranch(String isbn, String branchId) {
        findByIdOrThrow(branchId);
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + isbn));

        book.setBranchId(branchId);
        bookRepository.save(book);
        logger.info(String.format("Book '%s' assigned to branch '%s'", isbn, branchId));
    }

    public void transferBook(String isbn, String fromBranchId, String toBranchId) {
        findByIdOrThrow(fromBranchId);
        findByIdOrThrow(toBranchId);

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + isbn));

        if (!fromBranchId.equals(book.getBranchId())) {
            throw new IllegalStateException(
                    String.format("Book '%s' is not at branch '%s'", isbn, fromBranchId));
        }

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new IllegalStateException(
                    String.format("Cannot transfer book '%s' — status is %s", isbn, book.getStatus()));
        }

        book.setBranchId(toBranchId);
        bookRepository.save(book);
        logger.info(String.format("Book '%s' transferred from '%s' to '%s'", isbn, fromBranchId, toBranchId));
    }

    public List<Book> getBooksAtBranch(String branchId) {
        findByIdOrThrow(branchId);
        return bookRepository.findByBranch(branchId);
    }
}
