package prog.util;

/**
 * Error that can be shown directly to the ATM user (wrong PIN, low balance, DB problem...).
 */
public class AtmException extends RuntimeException {

    public AtmException(String message) {
        super(message);
    }

    public AtmException(String message, Throwable cause) {
        super(message, cause);
    }
}
