package prog.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import prog.model.Account;
import prog.model.TransactionRecord;
import prog.util.AtmException;
import prog.util.DBConnection;
import prog.util.DatabaseInitializer;

/**
 * Integration tests for the full service + DAO + MySQL flow.
 *
 * These tests use a separate database "bankmanagementsystem_test" which is dropped at the end,
 * so the real demo database "bankmanagementsystem" is never touched.
 * If MySQL is not reachable on 127.0.0.1:3306 the tests are skipped with a clear message.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AtmServiceIntegrationTest {

    private static final String TEST_DB_NAME = "bankmanagementsystem_test";
    private static final String TEST_DB_URL =
            "jdbc:mysql://127.0.0.1:3306/" + TEST_DB_NAME
                    + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String CLEANUP_URL =
            "jdbc:mysql://127.0.0.1:3306/mysql?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private AtmService service;
    private String originalDbUrl;

    @BeforeAll
    void rememberOriginalDbUrl() {
        originalDbUrl = System.getProperty("ATM_DB_URL");
    }

    @BeforeEach
    void resetTestDatabase() {
        System.setProperty("ATM_DB_URL", TEST_DB_URL);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DROP TABLE IF EXISTS transactions");
            st.executeUpdate("DROP TABLE IF EXISTS accounts");
        } catch (SQLException ex) {
            Assumptions.assumeTrue(false,
                    "MySQL is not available on 127.0.0.1:3306 for integration tests. "
                            + "Start MySQL first (scripts\\start-mysql.cmd). Reason: " + ex.getMessage());
            return;
        }
        DatabaseInitializer.initialize();
        service = new AtmService();
    }

    @AfterAll
    void dropTestDatabase() {
        System.setProperty("ATM_DB_URL", CLEANUP_URL);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DROP DATABASE IF EXISTS " + TEST_DB_NAME);
        } catch (SQLException ignored) {
            // Nothing to clean up if MySQL is unavailable
        } finally {
            if (originalDbUrl == null) {
                System.clearProperty("ATM_DB_URL");
            } else {
                System.setProperty("ATM_DB_URL", originalDbUrl);
            }
        }
    }

    @Test
    void demoAccountIsSeededAndCanLogin() {
        Account demo = service.login("5040936000000001", "1234");
        assertEquals("Demo User", demo.getName());
        assertAmount("5000", service.getBalance(demo));
        assertEquals(1, service.getMiniStatement(demo).size());
    }

    @Test
    void loginRejectsWrongCardPinAndBlankInputs() {
        assertThrows(AtmException.class, () -> service.login("5040936000000001", "0000"));
        assertThrows(AtmException.class, () -> service.login("5040936000000099", "1234"));
        assertThrows(AtmException.class, () -> service.login("", "1234"));
        assertThrows(AtmException.class, () -> service.login("5040936000000001", ""));
        assertThrows(AtmException.class, () -> service.login(null, null));
        assertThrows(AtmException.class, () -> service.login("' OR '1'='1", "' OR '1'='1"));
        assertThrows(AtmException.class, () -> service.login("5040936000000001", "' OR '1'='1"));

        Account demo = service.login("  5040936000000001  ", "1234");
        assertEquals("Demo User", demo.getName());
    }

    @Test
    void registrationGeneratesCardPinAndHashedStorage() throws SQLException {
        RegisteredAccount registered = register("Test User");

        assertTrue(registered.account.getAccountId() > 0);
        assertTrue(registered.account.getCardNumber().matches("5040936\\d{9}"));
        assertTrue(registered.pin.matches("\\d{4}"));

        String storedHash = fetchPinHash(registered.account.getCardNumber());
        assertNotEquals(registered.pin, storedHash);
        assertTrue(storedHash.startsWith("$2a$"));

        Account loggedIn = service.login(registered.account.getCardNumber(), registered.pin);
        assertEquals("Test User", loggedIn.getName());
        assertAmount("0", service.getBalance(loggedIn));
        assertTrue(service.getMiniStatement(loggedIn).isEmpty());
        assertEquals(2, countAccounts());
        assertEquals(0, countTransactions(registered.account.getAccountId()));
    }

    @Test
    void registrationGeneratesUniqueCardNumbers() {
        Set<String> cardNumbers = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            RegisteredAccount registered = register("User " + i);
            assertTrue(cardNumbers.add(registered.account.getCardNumber()),
                    "Duplicate card number generated: " + registered.account.getCardNumber());
        }
        assertEquals(5, cardNumbers.size());
    }

    @Test
    void registrationFailsForInvalidAccountWithoutSaving() throws SQLException {
        Account invalid = baseAccount("Invalid User");
        invalid.setName(null);
        assertThrows(AtmException.class, () -> service.registerAccount(invalid));
        assertEquals(1, countAccounts()); // only demo account remains
    }

    @Test
    void depositUpdatesBalanceAndWritesHistoryRow() throws SQLException {
        RegisteredAccount registered = register("Depositor");

        service.deposit(registered.account, new BigDecimal("1000.00"));

        assertAmount("1000", service.getBalance(registered.account));
        List<TransactionRecord> records = service.getMiniStatement(registered.account);
        assertEquals(1, records.size());
        assertEquals("DEPOSIT", records.get(0).getType());
        assertAmount("1000", records.get(0).getAmount());
        assertNotNull(records.get(0).getDate());
        assertEquals("DEPOSIT", latestTransactionType(registered.account.getAccountId()));
        assertAmount("1000", latestTransactionAmount(registered.account.getAccountId()));
        assertAmount("1000", latestBalanceAfter(registered.account.getAccountId()));
    }

    @Test
    void depositAndWithdrawSupportDecimalAmounts() {
        RegisteredAccount registered = register("Decimal User");
        service.deposit(registered.account, new BigDecimal("250.50"));
        service.withdraw(registered.account, new BigDecimal("50.25"));
        assertAmount("200.25", service.getBalance(registered.account));
        service.deposit(registered.account, new BigDecimal("0.10"));
        assertAmount("200.35", service.getBalance(registered.account));
    }

    @Test
    void depositRejectsNullOrNonPositiveAmounts() throws SQLException {
        RegisteredAccount registered = register("Invalid Deposit");
        BigDecimal[] invalidAmounts = {null, BigDecimal.ZERO, new BigDecimal("-0.01"), new BigDecimal("-100")};
        for (BigDecimal amount : invalidAmounts) {
            assertThrows(AtmException.class, () -> service.deposit(registered.account, amount));
        }
        assertAmount("0", service.getBalance(registered.account));
        assertEquals(0, countTransactions(registered.account.getAccountId()));
    }

    @Test
    void withdrawUpdatesBalanceAndWritesHistoryRow() throws SQLException {
        RegisteredAccount registered = register("Withdrawer");
        service.deposit(registered.account, new BigDecimal("1000"));
        service.withdraw(registered.account, new BigDecimal("300"));

        assertAmount("700", service.getBalance(registered.account));
        List<TransactionRecord> records = service.getMiniStatement(registered.account);
        assertEquals(2, records.size());
        assertEquals("WITHDRAWAL", records.get(0).getType());
        assertAmount("300", records.get(0).getAmount());
        assertEquals("DEPOSIT", records.get(1).getType());
        assertAmount("700", latestBalanceAfter(registered.account.getAccountId()));
        assertEquals("WITHDRAWAL", latestTransactionType(registered.account.getAccountId()));
    }

    @Test
    void withdrawRejectsInsufficientBalanceAndKeepsDataUnchanged() throws SQLException {
        RegisteredAccount registered = register("Low Balance");
        service.deposit(registered.account, new BigDecimal("500"));

        AtmException ex = assertThrows(AtmException.class,
                () -> service.withdraw(registered.account, new BigDecimal("500.01")));
        assertTrue(ex.getMessage().contains("Insufficient Balance"));
        assertAmount("500", service.getBalance(registered.account));
        assertEquals(1, service.getMiniStatement(registered.account).size());
        assertEquals(1, countTransactions(registered.account.getAccountId()));
    }

    @Test
    void withdrawAllowsExactBalanceAndExactLimit() throws SQLException {
        RegisteredAccount registered = register("Exact Limit User");
        service.deposit(registered.account, new BigDecimal("10000"));
        service.withdraw(registered.account, new BigDecimal("10000"));

        assertAmount("0", service.getBalance(registered.account));
        assertEquals(2, service.getMiniStatement(registered.account).size());
        assertAmount("0", latestBalanceAfter(registered.account.getAccountId()));
    }

    @Test
    void withdrawRejectsAboveLimitAndInvalidAmounts() throws SQLException {
        RegisteredAccount registered = register("Limit User");
        service.deposit(registered.account, new BigDecimal("50000"));
        BigDecimal[] invalidAmounts = {
                new BigDecimal("10000.01"),
                new BigDecimal("10001"),
                BigDecimal.ZERO,
                new BigDecimal("-1"),
                null
        };
        for (BigDecimal amount : invalidAmounts) {
            assertThrows(AtmException.class, () -> service.withdraw(registered.account, amount));
        }
        assertAmount("50000", service.getBalance(registered.account));
        assertEquals(1, service.getMiniStatement(registered.account).size());
    }

    @Test
    void miniStatementReturnsLatestTenTransactionsNewestFirst() throws SQLException {
        RegisteredAccount registered = register("Many Transactions");
        for (int i = 1; i <= 12; i++) {
            service.deposit(registered.account, BigDecimal.valueOf(i));
        }

        List<TransactionRecord> records = service.getMiniStatement(registered.account);
        assertEquals(10, records.size());
        for (int i = 0; i < 10; i++) {
            assertEquals("DEPOSIT", records.get(i).getType());
            assertAmount(String.valueOf(12 - i), records.get(i).getAmount());
        }
        assertEquals(12, countTransactions(registered.account.getAccountId()));
        assertAmount("78", service.getBalance(registered.account)); // 1 + 2 + ... + 12
    }

    @Test
    void pinChangeValidatesInputAndRehashesPin() throws SQLException {
        RegisteredAccount registered = register("Pin User");
        String originalHash = fetchPinHash(registered.account.getCardNumber());

        String[] invalidPins = {null, "", "123", "12345", "12a4", "    "};
        for (String badPin : invalidPins) {
            assertThrows(AtmException.class, () -> service.changePin(registered.account, badPin));
        }
        assertThrows(AtmException.class, () -> service.verifyPin(registered.account, "0000"));
        assertThrows(AtmException.class, () -> service.verifyPin(registered.account, ""));
        service.verifyPin(registered.account, registered.pin);

        String newPin = registered.pin.equals("5678") ? "5679" : "5678";
        service.changePin(registered.account, newPin);

        String newHash = fetchPinHash(registered.account.getCardNumber());
        assertNotEquals(originalHash, newHash);
        assertTrue(newHash.startsWith("$2a$"));
        assertNotEquals(newPin, newHash);

        assertThrows(AtmException.class,
                () -> service.login(registered.account.getCardNumber(), registered.pin));
        assertNotNull(service.login(registered.account.getCardNumber(), newPin));
        service.verifyPin(registered.account, newPin);
        assertThrows(AtmException.class, () -> service.verifyPin(registered.account, registered.pin));
    }

    @Test
    void accountsRemainIsolatedEvenWhenPinsMatch() {
        RegisteredAccount first = register("First User");
        RegisteredAccount second = register("Second User");

        // Make both accounts use the same PIN - transactions and balances must still stay separate.
        service.changePin(first.account, second.pin);
        service.deposit(first.account, new BigDecimal("100"));
        service.deposit(second.account, new BigDecimal("250"));

        Account firstLogin = service.login(first.account.getCardNumber(), second.pin);
        Account secondLogin = service.login(second.account.getCardNumber(), second.pin);
        assertAmount("100", service.getBalance(firstLogin));
        assertAmount("250", service.getBalance(secondLogin));

        List<TransactionRecord> firstRecords = service.getMiniStatement(firstLogin);
        List<TransactionRecord> secondRecords = service.getMiniStatement(secondLogin);
        assertEquals(1, firstRecords.size());
        assertAmount("100", firstRecords.get(0).getAmount());
        assertEquals(1, secondRecords.size());
        assertAmount("250", secondRecords.get(0).getAmount());

        service.closeAccount(firstLogin);
        assertNotNull(service.login(second.account.getCardNumber(), second.pin));
        assertAmount("250", service.getBalance(second.account));
    }

    @Test
    void closeAccountDeletesAccountAndCascadesTransactions() throws SQLException {
        RegisteredAccount registered = register("Close Me");
        service.deposit(registered.account, new BigDecimal("500"));
        int accountId = registered.account.getAccountId();
        String cardNumber = registered.account.getCardNumber();

        service.closeAccount(registered.account);

        assertThrows(AtmException.class, () -> service.login(cardNumber, registered.pin));
        assertEquals(1, countAccounts()); // only demo account remains
        assertEquals(0, countTransactions(accountId));
        assertThrows(AtmException.class, () -> service.getBalance(registered.account));
        assertThrows(AtmException.class,
                () -> service.deposit(registered.account, new BigDecimal("10")));
    }

    @Test
    void operationsRejectMissingOrUnsavedAccount() {
        Account unsaved = new Account();
        assertThrows(AtmException.class, () -> service.deposit(unsaved, BigDecimal.TEN));
        assertThrows(AtmException.class, () -> service.withdraw(unsaved, BigDecimal.TEN));
        assertThrows(AtmException.class, () -> service.getBalance(unsaved));
        assertThrows(AtmException.class, () -> service.getMiniStatement(unsaved));
        assertThrows(AtmException.class, () -> service.verifyPin(unsaved, "1234"));
        assertThrows(AtmException.class, () -> service.changePin(unsaved, "1234"));
        assertThrows(AtmException.class, () -> service.closeAccount(unsaved));
        assertThrows(AtmException.class, () -> service.deposit(null, BigDecimal.TEN));
        assertThrows(AtmException.class, () -> service.withdraw(null, BigDecimal.TEN));
    }

    // ---------- helpers ----------

    private static final class RegisteredAccount {
        private final Account account;
        private final String pin;

        private RegisteredAccount(Account account, String pin) {
            this.account = account;
            this.pin = pin;
        }
    }

    private RegisteredAccount register(String name) {
        Account account = baseAccount(name);
        String pin = service.registerAccount(account);
        return new RegisteredAccount(account, pin);
    }

    private static Account baseAccount(String name) {
        Account account = new Account();
        account.setFormNo("4321");
        account.setName(name);
        account.setFatherName("Test Father");
        account.setDob("01/01/2000");
        account.setGender("Male");
        account.setEmail("test@example.com");
        account.setMaritalStatus("Unmarried");
        account.setAddress("Test Address");
        account.setCity("Pune");
        account.setPincode("411001");
        account.setState("Maharashtra");
        account.setReligion("Other");
        account.setCategory("General");
        account.setIncome("Null");
        account.setEducation("Graduate");
        account.setOccupation("Student");
        account.setPan("ABCDE1234F");
        account.setAadhar("123456789012");
        account.setSeniorCitizen("No");
        account.setExistingAccount("No");
        account.setAccountType("Saving Account");
        account.setFacilities("ATM Card");
        return account;
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertNotNull(actual, "Amount should not be null");
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "Expected amount " + expected + " but was " + actual);
    }

    private String fetchPinHash(String cardNumber) throws SQLException {
        String sql = "SELECT pin_hash FROM accounts WHERE card_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Account not found for card " + cardNumber);
                return rs.getString("pin_hash");
            }
        }
    }

    private int countAccounts() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM accounts");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private int countTransactions(int accountId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private String latestTransactionType(int accountId) throws SQLException {
        String sql = "SELECT type FROM transactions WHERE account_id = ? "
                + "ORDER BY transaction_id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "No transaction found for account " + accountId);
                return rs.getString("type");
            }
        }
    }

    private BigDecimal latestTransactionAmount(int accountId) throws SQLException {
        String sql = "SELECT amount FROM transactions WHERE account_id = ? "
                + "ORDER BY transaction_id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "No transaction found for account " + accountId);
                return rs.getBigDecimal("amount");
            }
        }
    }

    private BigDecimal latestBalanceAfter(int accountId) throws SQLException {
        String sql = "SELECT balance_after FROM transactions WHERE account_id = ? "
                + "ORDER BY transaction_id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "No transaction found for account " + accountId);
                return rs.getBigDecimal("balance_after");
            }
        }
    }
}
