package prog.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import prog.model.TransactionRecord;

/**
 * All database operations for the transactions table.
 *
 * CREATE -> insert(...)
 * READ   -> findRecentByAccountId(...)
 */
public class TransactionDao {

    public void insert(Connection conn, int accountId, String type,
                       BigDecimal amount, BigDecimal balanceAfter) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, type, amount, balance_after) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, balanceAfter);
            ps.executeUpdate();
        }
    }

    /** Returns the latest transactions of one account, newest first. */
    public List<TransactionRecord> findRecentByAccountId(Connection conn, int accountId, int limit)
            throws SQLException {
        String sql = "SELECT transaction_date, type, amount "
                + "FROM transactions WHERE account_id = ? "
                + "ORDER BY transaction_id DESC LIMIT ?";
        List<TransactionRecord> records = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp timestamp = rs.getTimestamp("transaction_date");
                    LocalDateTime date = (timestamp == null) ? null : timestamp.toLocalDateTime();
                    records.add(new TransactionRecord(
                            date,
                            rs.getString("type"),
                            rs.getBigDecimal("amount")));
                }
            }
        }
        return records;
    }
}
