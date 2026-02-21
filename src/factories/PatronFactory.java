package factories;

import Entities.Patron;

import java.util.UUID;
import java.util.logging.Logger;

public class PatronFactory {

    private static final Logger logger = Logger.getLogger(PatronFactory.class.getName());

    private PatronFactory() {}

    public static Patron create(String name, String email, String phone) {
        String patronId = "P-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return createWithId(patronId, name, email, phone);
    }

    public static Patron createWithId(String patronId, String name, String email, String phone) {
        name  = name.trim();
        email = (email == null) ? "" : email.trim();
        phone = (phone == null) ? "" : phone.trim();

        Patron patron = new Patron(patronId, name, email, phone);
        logger.fine(String.format("[PatronFactory] Created: %s", patron));
        return patron;
    }
}
