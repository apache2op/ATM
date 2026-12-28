package prog.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import prog.util.AtmException;

class BankTransactionTest {

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    @Test
    void depositAddsAmountToBalance() {
        BankTransaction transaction = new DepositTransaction(new BigDecimal("250.50"));
        assertEquals("DEPOSIT", transaction.getType());
        assertAmount("1250.50", transaction.apply(new BigDecimal("1000.00")));
    }

    @Test
    void withdrawalSubtractsAmountFromBalance() {
        BankTransaction transaction = new WithdrawalTransaction(new BigDecimal("300"));
        assertEquals("WITHDRAWAL", transaction.getType());
        assertAmount("700", transaction.apply(new BigDecimal("1000")));
    }

    @Test
    void withdrawalFailsWhenBalanceIsInsufficient() {
        BankTransaction transaction = new WithdrawalTransaction(new BigDecimal("300"));
        assertThrows(AtmException.class, () -> transaction.apply(new BigDecimal("100")));
    }

    @Test
    void withdrawalRejectsAmountAboveLimit() {
        assertThrows(AtmException.class, () -> new WithdrawalTransaction(new BigDecimal("10001")));
    }

    @Test
    void withdrawalAllowsExactLimitAndExactBalance() {
        BankTransaction transaction = new WithdrawalTransaction(new BigDecimal("10000"));
        assertAmount("0", transaction.apply(new BigDecimal("10000")));
        assertThrows(AtmException.class, () -> transaction.apply(new BigDecimal("9999.99")));
    }

    @Test
    void transactionRejectsZeroOrNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> new DepositTransaction(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new DepositTransaction(new BigDecimal("-50")));
        assertThrows(IllegalArgumentException.class, () -> new WithdrawalTransaction(new BigDecimal("-50")));
    }

    @Test
    void transactionRejectsNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> new DepositTransaction(null));
        assertThrows(IllegalArgumentException.class, () -> new WithdrawalTransaction(null));
    }

    @Test
    void depositPreservesDecimalPrecision() {
        BankTransaction transaction = new DepositTransaction(new BigDecimal("0.10"));
        assertAmount("0.30", transaction.apply(new BigDecimal("0.20")));
    }
}
