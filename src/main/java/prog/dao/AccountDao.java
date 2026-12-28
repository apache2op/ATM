package prog.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import prog.model.Account;

/**
 * All database operations for the accounts table.
 *
 * OOP - Abstraction:
 * The UI/service layers call these simple methods and never write SQL themselves.
 * Every query uses PreparedStatement with "?" placeholders, which prevents SQL injection.
 *
 * CRUD methods:
 *   CREATE -> insert(...)
 *   READ   -> findByCardNumber(...), findBalance(...), countAccounts(...)
 *   UPDATE -> updateBalance(...), updatePinHash(...)
 *   DELETE -> delete(...)
 */
public class AccountDao {

    public void insert(Connection conn, Account account, String pinHash) throws SQLException {
        String sql = "INSERT INTO accounts (form_no, full_name, father_name, dob, gender, email, "
                + "marital_status, address, city, pincode, state, religion, category, income, education, "
                + "occupation, pan, aadhar, senior_citizen, existing_account, account_type, card_number, "
                + "pin_hash, facilities, balance) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            ps.setString(i++, account.getFormNo());
            ps.setString(i++, account.getName());
            ps.setString(i++, account.getFatherName());
            ps.setString(i++, account.getDob());
            ps.setString(i++, account.getGender());
            ps.setString(i++, account.getEmail());
            ps.setString(i++, account.getMaritalStatus());
            ps.setString(i++, account.getAddress());
            ps.setString(i++, account.getCity());
            ps.setString(i++, account.getPincode());
            ps.setString(i++, account.getState());
            ps.setString(i++, account.getReligion());
            ps.setString(i++, account.getCategory());
            ps.setString(i++, account.getIncome());
            ps.setString(i++, account.getEducation());
            ps.setString(i++, account.getOccupation());
            ps.setString(i++, account.getPan());
            ps.setString(i++, account.getAadhar());
            ps.setString(i++, account.getSeniorCitizen());
            ps.setString(i++, account.getExistingAccount());
            ps.setString(i++, account.getAccountType());
            ps.setString(i++, account.getCardNumber());
            ps.setString(i++, pinHash);
            ps.setString(i++, account.getFacilities());
            ps.setBigDecimal(i++, account.getBalance());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    account.setAccountId(keys.getInt(1));
                }
            }
        }
    }

    public Account findByCardNumber(Connection conn, String cardNumber) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE card_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public String findPinHash(Connection conn, int accountId) throws SQLException {
        String sql = "SELECT pin_hash FROM accounts WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("pin_hash");
                }
                throw new SQLException("Account not found: " + accountId);
            }
        }
    }

    public boolean existsByCardNumber(Connection conn, String cardNumber) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE card_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public BigDecimal findBalance(Connection conn, int accountId) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
                throw new SQLException("Account not found: " + accountId);
            }
        }
    }

    /** Reads the balance and locks the row until the transaction is committed. */
    public BigDecimal findBalanceForUpdate(Connection conn, int accountId) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
                throw new SQLException("Account not found: " + accountId);
            }
        }
    }

    public void updateBalance(Connection conn, int accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    public void updatePinHash(Connection conn, int accountId, String newPinHash) throws SQLException {
        String sql = "UPDATE accounts SET pin_hash = ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPinHash);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    /** Deletes the account. Its transactions are removed by ON DELETE CASCADE. */
    public void delete(Connection conn, int accountId) throws SQLException {
        String sql = "DELETE FROM accounts WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.executeUpdate();
        }
    }

    public int countAccounts(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setFormNo(rs.getString("form_no"));
        account.setName(rs.getString("full_name"));
        account.setFatherName(rs.getString("father_name"));
        account.setDob(rs.getString("dob"));
        account.setGender(rs.getString("gender"));
        account.setEmail(rs.getString("email"));
        account.setMaritalStatus(rs.getString("marital_status"));
        account.setAddress(rs.getString("address"));
        account.setCity(rs.getString("city"));
        account.setPincode(rs.getString("pincode"));
        account.setState(rs.getString("state"));
        account.setReligion(rs.getString("religion"));
        account.setCategory(rs.getString("category"));
        account.setIncome(rs.getString("income"));
        account.setEducation(rs.getString("education"));
        account.setOccupation(rs.getString("occupation"));
        account.setPan(rs.getString("pan"));
        account.setAadhar(rs.getString("aadhar"));
        account.setSeniorCitizen(rs.getString("senior_citizen"));
        account.setExistingAccount(rs.getString("existing_account"));
        account.setAccountType(rs.getString("account_type"));
        account.setCardNumber(rs.getString("card_number"));
        account.setFacilities(rs.getString("facilities"));
        account.setBalance(rs.getBigDecimal("balance"));
        return account;
    }
}
