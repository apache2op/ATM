package prog.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import prog.dao.AccountDao;
import prog.dao.TransactionDao;
import prog.model.Account;

/**
 * Prepares the database when the program starts:
 * 1. creates the tables if they do not exist
 * 2. adds one demo account so the app can be tested immediately
 */
public final class DatabaseInitializer {

    private static final String CREATE_ACCOUNTS =
            "CREATE TABLE IF NOT EXISTS accounts ("
            + "account_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "form_no VARCHAR(20) NOT NULL,"
            + "full_name VARCHAR(100) NOT NULL,"
            + "father_name VARCHAR(100) NOT NULL,"
            + "dob VARCHAR(20) NOT NULL,"
            + "gender VARCHAR(20) NOT NULL,"
            + "email VARCHAR(100) NOT NULL,"
            + "marital_status VARCHAR(20) NOT NULL,"
            + "address VARCHAR(200) NOT NULL,"
            + "city VARCHAR(50) NOT NULL,"
            + "pincode VARCHAR(10) NOT NULL,"
            + "state VARCHAR(50) NOT NULL,"
            + "religion VARCHAR(30),"
            + "category VARCHAR(30),"
            + "income VARCHAR(30),"
            + "education VARCHAR(50),"
            + "occupation VARCHAR(50),"
            + "pan VARCHAR(20),"
            + "aadhar VARCHAR(20),"
            + "senior_citizen VARCHAR(5),"
            + "existing_account VARCHAR(5),"
            + "account_type VARCHAR(40) NOT NULL,"
            + "card_number VARCHAR(16) NOT NULL UNIQUE,"
            + "pin_hash VARCHAR(255) NOT NULL,"
            + "facilities VARCHAR(255),"
            + "balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,"
            + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
            + ") ENGINE=InnoDB";

    private static final String CREATE_TRANSACTIONS =
            "CREATE TABLE IF NOT EXISTS transactions ("
            + "transaction_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "account_id INT NOT NULL,"
            + "transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
            + "type VARCHAR(20) NOT NULL,"
            + "amount DECIMAL(12,2) NOT NULL,"
            + "balance_after DECIMAL(12,2) NOT NULL,"
            + "CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) "
            + "REFERENCES accounts(account_id) ON DELETE CASCADE"
            + ") ENGINE=InnoDB";

    private DatabaseInitializer() {
        // utility class - never created
    }

    public static void initialize() {
        try (Connection conn = DBConnection.getConnection()) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(CREATE_ACCOUNTS);
                st.executeUpdate(CREATE_TRANSACTIONS);
            }
            seedDemoAccount(conn);
        } catch (SQLException ex) {
            throw new AtmException(
                    "Could not connect to MySQL or prepare the database.\n"
                    + "Make sure MySQL is running and db.properties has the right username/password.\n\n"
                    + "Details: " + ex.getMessage(), ex);
        }
    }

    private static void seedDemoAccount(Connection conn) throws SQLException {
        AccountDao accountDao = new AccountDao();
        if (accountDao.countAccounts(conn) > 0) {
            return; // database already has accounts
        }

        Account demo = new Account();
        demo.setFormNo("1000");
        demo.setName("Demo User");
        demo.setFatherName("Demo Father");
        demo.setDob("01/01/2000");
        demo.setGender("Male");
        demo.setEmail("demo@example.com");
        demo.setMaritalStatus("Unmarried");
        demo.setAddress("Demo Address");
        demo.setCity("Demo City");
        demo.setPincode("400001");
        demo.setState("Maharashtra");
        demo.setReligion("Other");
        demo.setCategory("General");
        demo.setIncome("Null");
        demo.setEducation("Graduate");
        demo.setOccupation("Student");
        demo.setPan("ABCDE1234F");
        demo.setAadhar("123456789012");
        demo.setSeniorCitizen("No");
        demo.setExistingAccount("No");
        demo.setAccountType("Saving Account");
        demo.setCardNumber("5040936000000001");
        demo.setFacilities("ATM Card, Internet Banking");
        demo.setBalance(new BigDecimal("5000.00"));

        accountDao.insert(conn, demo, PasswordUtil.hash("1234"));
        new TransactionDao().insert(conn, demo.getAccountId(), "DEPOSIT",
                new BigDecimal("5000.00"), new BigDecimal("5000.00"));
    }
}
