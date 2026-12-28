package prog.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read-only view of one row from the transactions table (used by Mini Statement). */
public class TransactionRecord {

    private final LocalDateTime date;
    private final String type;
    private final BigDecimal amount;

    public TransactionRecord(LocalDateTime date, String type, BigDecimal amount) {
        this.date = date;
        this.type = type;
        this.amount = amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
