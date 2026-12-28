package prog.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Small input-validation helpers shared by all screens. */
public final class ValidationUtil {

    private ValidationUtil() {
        // utility class - never created
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** Converts text like "500" or "500.50" into a positive amount. */
    public static BigDecimal parseAmount(String text) {
        if (isBlank(text)) {
            throw new AtmException("Please enter the amount");
        }
        String cleaned = text.trim();
        if (!cleaned.matches("\\d{1,9}(\\.\\d{1,2})?")) {
            throw new AtmException("Please enter a valid amount (numbers only, up to 2 decimals)");
        }
        BigDecimal amount = new BigDecimal(cleaned);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AtmException("Amount must be greater than 0");
        }
        return amount;
    }

    /** A PIN must be exactly 4 digits. */
    public static void validatePin(String pin) {
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new AtmException("PIN must be exactly 4 digits");
        }
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");
    }

    /** Shows amounts nicely: 500.00 -> "500", 500.50 -> "500.50". */
    public static String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        BigDecimal stripped = amount.stripTrailingZeros();
        if (stripped.scale() <= 0) {
            return stripped.toBigInteger().toString();
        }
        return stripped.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
