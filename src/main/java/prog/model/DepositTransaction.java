package prog.model;

import java.math.BigDecimal;

/** Adds money to an account balance. */
public class DepositTransaction extends BankTransaction {

    public DepositTransaction(BigDecimal amount) {
        super(amount);
    }

    @Override
    public String getType() {
        return "DEPOSIT";
    }

    @Override
    public BigDecimal apply(BigDecimal currentBalance) {
        return currentBalance.add(getAmount());
    }
}
