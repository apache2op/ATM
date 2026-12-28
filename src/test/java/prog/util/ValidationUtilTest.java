package prog.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValidationUtilTest {

    @Test
    void parseAmountAcceptsPositiveNumbers() {
        assertEquals(0, new BigDecimal("500").compareTo(ValidationUtil.parseAmount("500")));
        assertEquals(0, new BigDecimal("500.25").compareTo(ValidationUtil.parseAmount(" 500.25 ")));
    }

    @Test
    void parseAmountAcceptsBoundaryValues() {
        assertEquals(0, new BigDecimal("0.01").compareTo(ValidationUtil.parseAmount("0.01")));
        assertEquals(0, new BigDecimal("999999999.99")
                .compareTo(ValidationUtil.parseAmount("999999999.99")));
    }

    @Test
    void parseAmountRejectsInvalidValues() {
        assertThrows(AtmException.class, () -> ValidationUtil.parseAmount(""));
        assertThrows(AtmException.class, () -> ValidationUtil.parseAmount(null));
        assertThrows(AtmException.class, () -> ValidationUtil.parseAmount("0"));
        assertThrows(AtmException.class, () -> ValidationUtil.parseAmount("-100"));
        assertThrows(AtmException.class, () -> ValidationUtil.parseAmount("abc"));
        assertThrows(AtmException.class, () -> ValidationUtil.parseAmount("10.123"));
        assertThrows(AtmException.class, () -> ValidationUtil.parseAmount("1000000000"));
    }

    @Test
    void validatePinAcceptsOnlyFourDigits() {
        ValidationUtil.validatePin("1234");
        assertThrows(AtmException.class, () -> ValidationUtil.validatePin(""));
        assertThrows(AtmException.class, () -> ValidationUtil.validatePin("123"));
        assertThrows(AtmException.class, () -> ValidationUtil.validatePin("12345"));
        assertThrows(AtmException.class, () -> ValidationUtil.validatePin("12ab"));
        assertThrows(AtmException.class, () -> ValidationUtil.validatePin(null));
    }

    @Test
    void emailValidationWorks() {
        assertTrue(ValidationUtil.isValidEmail("user@example.com"));
        assertFalse(ValidationUtil.isValidEmail("not-an-email"));
        assertFalse(ValidationUtil.isValidEmail(null));
    }

    @Test
    void formatAmountHidesUnnecessaryDecimals() {
        assertEquals("500", ValidationUtil.formatAmount(new BigDecimal("500.00")));
        assertEquals("500.50", ValidationUtil.formatAmount(new BigDecimal("500.50")));
        assertEquals("1234.50", ValidationUtil.formatAmount(new BigDecimal("1234.5")));
        assertEquals("0", ValidationUtil.formatAmount(BigDecimal.ZERO));
        assertEquals("0", ValidationUtil.formatAmount(null));
    }
}
