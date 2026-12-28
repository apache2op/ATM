package prog.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AccountTest {

    @Test
    void maskedCardNumberHidesMiddleDigits() {
        Account account = new Account();
        account.setCardNumber("5040936000000001");
        assertEquals("5040XXXXXXXX0001", account.getMaskedCardNumber());
    }

    @Test
    void maskedCardNumberHandlesMissingOrShortCard() {
        Account account = new Account();
        assertEquals("XXXX", account.getMaskedCardNumber());
        account.setCardNumber("12345");
        assertEquals("XXXX", account.getMaskedCardNumber());
    }

    @Test
    void balanceDefaultsToZeroAndNullBecomesZero() {
        Account account = new Account();
        assertEquals(0, account.getBalance().compareTo(BigDecimal.ZERO));
        account.setBalance(new BigDecimal("123.45"));
        assertEquals(0, account.getBalance().compareTo(new BigDecimal("123.45")));
        account.setBalance(null);
        assertEquals(0, account.getBalance().compareTo(BigDecimal.ZERO));
    }
}
