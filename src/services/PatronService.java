package services;

import Entities.LendingRecord;
import Entities.Patron;
import repositories.LendingRepository;
import repositories.PatronRepository;

import java.util.List;
import java.util.logging.Logger;

public class PatronService {

    private static final Logger logger = Logger.getLogger(PatronService.class.getName());

    private final PatronRepository patronRepository;
    private final LendingRepository lendingRepository;

    public PatronService(PatronRepository patronRepository, LendingRepository lendingRepository) {
        this.patronRepository  = patronRepository;
        this.lendingRepository = lendingRepository;
    }

    public void addPatron(Patron patron) {
        if (patronRepository.findById(patron.getPatronId()).isPresent()) {
            throw new IllegalArgumentException("Patron with ID " + patron.getPatronId() + " already exists.");
        }
        patronRepository.save(patron);
        logger.info("Patron registered: " + patron);
    }

    public void updatePatron(String patronId, String newName, String newEmail, String newPhone) {
        Patron patron = findByIdOrThrow(patronId);
        if (newName  != null && !newName.isBlank())  patron.setName(newName);
        if (newEmail != null && !newEmail.isBlank()) patron.setEmail(newEmail);
        if (newPhone != null && !newPhone.isBlank()) patron.setPhone(newPhone);
        patronRepository.save(patron);
        logger.info("Patron updated: " + patron);
    }

    public void removePatron(String patronId) {
        Patron patron = findByIdOrThrow(patronId);
        if (!patron.getCurrentBorrows().isEmpty()) {
            throw new IllegalStateException("Cannot remove patron who has active borrows.");
        }
        patronRepository.delete(patronId);
        logger.info("Patron removed: ID=" + patronId);
    }

    public Patron findByIdOrThrow(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException("Patron not found: ID=" + patronId));
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }

    public List<LendingRecord> getBorrowingHistory(String patronId) {
        findByIdOrThrow(patronId);
        return lendingRepository.findByPatron(patronId);
    }
}
