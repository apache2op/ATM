package prog.model;

import java.math.BigDecimal;
import prog.util.AtmException;

/** Removes money from an account balance, with the ATM withdrawal rules applied. */
public class WithdrawalTransaction extends BankTransaction {

    public static final BigDecimal MAX_WITHDRAWAL = new BigDecimal("10000");

    public WithdrawalTransaction(BigDecimal amount) {
        super(amount);
        if (amount.compareTo(MAX_WITHDRAWAL) > 0) {
            throw new AtmException("Maximum withdrawal is Rs. " + MAX_WITHDRAWAL.toPlainString());
        }
    }

    @Override
    public String getType() {
        return "WITHDRAWAL";
    }

    @Override
    public BigDecimal apply(BigDecimal currentBalance) {
        if (currentBalance.compareTo(getAmount()) < 0) {
            throw new AtmException("Insufficient Balance");
        }
        return currentBalance.subtract(getAmount());
    }
}
