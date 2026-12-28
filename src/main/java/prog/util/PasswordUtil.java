package prog.util;

import org.mindrot.jbcrypt.BCrypt;

/** Hashes and verifies PINs with BCrypt so plain-text PINs are never stored in MySQL. */
public final class PasswordUtil {

    private PasswordUtil() {
        // utility class - never created
    }

    public static String hash(String plainPin) {
        return BCrypt.hashpw(plainPin, BCrypt.gensalt());
    }

    public static boolean verify(String plainPin, String storedHash) {
        if (plainPin == null || storedHash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPin, storedHash);
        } catch (IllegalArgumentException ex) {
            // Stored value is not a valid BCrypt hash
            return false;
        }
    }
}
