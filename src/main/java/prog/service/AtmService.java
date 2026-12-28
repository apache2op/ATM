package prog.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import prog.dao.AccountDao;
import prog.dao.TransactionDao;
import prog.model.Account;
import prog.model.BankTransaction;
import prog.model.DepositTransaction;
import prog.model.TransactionRecord;
import prog.model.WithdrawalTransaction;
import prog.util.AtmException;
import prog.util.DBConnection;
import prog.util.PasswordUtil;
import prog.util.ValidationUtil;

/**
 * Business logic of the ATM.
 *
 * OOP - Abstraction: the Swing screens call simple methods like deposit() or withdraw()
 * and do not know anything about SQL, hashing or database transactions.
 *
 * OOP - Polymorphism: performTransaction() accepts any BankTransaction
 * (DepositTransaction or WithdrawalTransaction) and calls its overridden methods.
 */
public class AtmService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MINI_STATEMENT_LIMIT = 10;

    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();

    /**
     * Saves a new account with a generated card number and PIN.
     *
     * @return the plain 4-digit PIN (shown once to the user, never stored in plain text)
     */
    public String registerAccount(Account account) {
        String plainPin = generatePin();
        try (Connection conn = DBConnection.getConnection()) {
            account.setCardNumber(generateUniqueCardNumber(conn));
            accountDao.insert(conn, account, PasswordUtil.hash(plainPin));
            return plainPin;
        } catch (SQLException ex) {
            throw new AtmException("Could not create your account. Please try again.\n" + ex.getMessage(), ex);
        }
    }

    /** Checks the card number and PIN and returns the logged-in account. */
    public Account login(String cardNumber, String pin) {
        if (ValidationUtil.isBlank(cardNumber) || ValidationUtil.isBlank(pin)) {
            throw new AtmException("Please enter both Card Number and PIN");
        }
        try (Connection conn = DBConnection.getConnection()) {
            Account account = accountDao.findByCardNumber(conn, cardNumber.trim());
            if (account == null) {
                throw new AtmException("Incorrect Card Number or PIN");
            }
            String storedHash = accountDao.findPinHash(conn, account.getAccountId());
            if (!PasswordUtil.verify(pin, storedHash)) {
                throw new AtmException("Incorrect Card Number or PIN");
            }
            return account;
        } catch (SQLException ex) {
            throw new AtmException("Database error while logging in.\n" + ex.getMessage(), ex);
        }
    }

    public void deposit(Account account, BigDecimal amount) {
        checkAccount(account);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AtmException("Amount must be greater than 0");
        }
        performTransaction(account, new DepositTransaction(amount));
    }

    public void withdraw(Account account, BigDecimal amount) {
        checkAccount(account);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AtmException("Amount must be greater than 0");
        }
        performTransaction(account, new WithdrawalTransaction(amount));
    }

    /**
     * Applies any transaction and saves both the new balance and the history row
     * inside one database transaction (commit on success, rollback on failure).
     */
    private void performTransaction(Account account, BankTransaction transaction) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal currentBalance = accountDao.findBalanceForUpdate(conn, account.getAccountId());
                BigDecimal newBalance = transaction.apply(currentBalance); // polymorphic call
                accountDao.updateBalance(conn, account.getAccountId(), newBalance);
                transactionDao.insert(conn, account.getAccountId(),
                        transaction.getType(), transaction.getAmount(), newBalance);
                conn.commit();
                account.setBalance(newBalance);
            } catch (AtmException | SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (AtmException ex) {
            throw ex;
        } catch (SQLException ex) {
            throw new AtmException("Transaction failed.\n" + ex.getMessage(), ex);
        }
    }

    public BigDecimal getBalance(Account account) {
        checkAccount(account);
        try (Connection conn = DBConnection.getConnection()) {
            BigDecimal balance = accountDao.findBalance(conn, account.getAccountId());
            account.setBalance(balance);
            return balance;
        } catch (SQLException ex) {
            throw new AtmException("Could not read balance.\n" + ex.getMessage(), ex);
        }
    }

    public List<TransactionRecord> getMiniStatement(Account account) {
        checkAccount(account);
        try (Connection conn = DBConnection.getConnection()) {
            return transactionDao.findRecentByAccountId(conn, account.getAccountId(), MINI_STATEMENT_LIMIT);
        } catch (SQLException ex) {
            throw new AtmException("Could not load mini statement.\n" + ex.getMessage(), ex);
        }
    }

    public void verifyPin(Account account, String pin) {
        checkAccount(account);
        if (ValidationUtil.isBlank(pin)) {
            throw new AtmException("Please enter your PIN");
        }
        try (Connection conn = DBConnection.getConnection()) {
            String storedHash = accountDao.findPinHash(conn, account.getAccountId());
            if (!PasswordUtil.verify(pin, storedHash)) {
                throw new AtmException("Incorrect PIN");
            }
        } catch (SQLException ex) {
            throw new AtmException("Could not verify PIN.\n" + ex.getMessage(), ex);
        }
    }

    public void changePin(Account account, String newPin) {
        checkAccount(account);
        ValidationUtil.validatePin(newPin);
        try (Connection conn = DBConnection.getConnection()) {
            accountDao.updatePinHash(conn, account.getAccountId(), PasswordUtil.hash(newPin));
        } catch (SQLException ex) {
            throw new AtmException("Could not change PIN.\n" + ex.getMessage(), ex);
        }
    }

    /** DELETE operation: removes the account and (by cascade) its transactions. */
    public void closeAccount(Account account) {
        checkAccount(account);
        try (Connection conn = DBConnection.getConnection()) {
            accountDao.delete(conn, account.getAccountId());
        } catch (SQLException ex) {
            throw new AtmException("Could not close account.\n" + ex.getMessage(), ex);
        }
    }

    private void checkAccount(Account account) {
        if (account == null || account.getAccountId() <= 0) {
            throw new AtmException("Please log in again");
        }
    }

    private String generatePin() {
        return String.valueOf(1000 + RANDOM.nextInt(9000)); // 1000 - 9999
    }

    private String generateUniqueCardNumber(Connection conn) throws SQLException {
        for (int attempt = 0; attempt < 10; attempt++) {
            String cardNumber = String.format(Locale.US, "5040936%09d", RANDOM.nextInt(1_000_000_000));
            if (!accountDao.existsByCardNumber(conn, cardNumber)) {
                return cardNumber;
            }
        }
        throw new AtmException("Could not generate a unique card number. Please try again.");
    }
}
