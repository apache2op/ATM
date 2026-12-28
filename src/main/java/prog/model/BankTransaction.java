package prog.model;

import java.math.BigDecimal;

/**
 * Abstract parent for all bank transactions.
 *
 * OOP - Abstraction + Inheritance:
 * DepositTransaction and WithdrawalTransaction extend this class and provide
 * their own getType() and apply() implementations.
 *
 * OOP - Polymorphism:
 * AtmService calls transaction.apply(balance) without caring whether the object
 * is a deposit or a withdrawal.
 */
public abstract class BankTransaction {

    private final BigDecimal amount;

    protected BankTransaction(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive");
        }
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    /** Type stored in the transactions table: DEPOSIT or WITHDRAWAL. */
    public abstract String getType();

    /** Returns the new balance after applying this transaction. */
    public abstract BigDecimal apply(BigDecimal currentBalance);
}
