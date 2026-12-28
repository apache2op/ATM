# 📘 Project Documentation — ATM Management System

## 1. Introduction

The **ATM Management System** is an educational desktop application built with **Java Swing** and **MySQL**. It simulates a real ATM kiosk: a silver ATM body with a recessed black screen, physical keypad, side function keys, card/cash/receipt slots, and a complete set of banking operations — login, account opening, balance enquiry, deposit, withdrawal, fast cash, mini statement, PIN change and account closure.

The project is designed for beginners learning **Java**, **JDBC**, **MySQL**, **OOP**, and **CRUD** operations. It is a **demo simulation**: no real cards, cash or banking data are involved. Every screen carries a visible **DEMO SIMULATION** watermark.

## 2. Objectives

- Demonstrate **CRUD** (Create, Read, Update, Delete) through real ATM operations backed by MySQL.
- Demonstrate the four pillars of **OOP**: Encapsulation, Abstraction, Inheritance and Polymorphism.
- Show secure JDBC practices: `PreparedStatement`, BCrypt PIN hashing and atomic transactions.
- Provide a realistic, single-window ATM kiosk UI with animations and keyboard/on-screen controls.
- Produce an easily runnable deliverable: a Maven build, a runnable JAR, and a single-file Windows `ATM.exe`.
- Provide SQL practice material and a local portable MySQL setup that works without admin rights.

## 3. Scope and Features

### Functional scope

| # | Feature | Description |
|---|---|---|
| 1 | Login | Card number + 4-digit PIN verified against BCrypt hash in MySQL |
| 2 | Signup (3 steps) | Personal details → KYC details → account type & facilities; saves once at the end; generates unique 16-digit card number and 4-digit PIN |
| 3 | Account Created slip | Displays generated card number and one-time PIN on a paper-style slip |
| 4 | Main Menu | 8 options accessible by click, side buttons or F1–F8 |
| 5 | Balance Enquiry | Fetches latest balance from DB and displays it on a balance card |
| 6 | Deposit | Adds money, records `DEPOSIT` transaction, updates balance atomically |
| 7 | Withdrawal | Validates amount, max Rs. 10,000, sufficient balance; records `WITHDRAWAL` |
| 8 | Fast Cash | Quick withdrawal amounts: Rs 100, 500, 1000, 2000, 5000, 10000 |
| 9 | Mini Statement | Receipt-style list of latest 10 transactions + available balance |
| 10 | PIN Change | Validates new 4-digit PIN, updates BCrypt hash |
| 11 | Close Account | Two-step flow: verify PIN → confirm permanent deletion (transactions cascade) |
| 12 | Logout | Thank-you screen with auto-return to Login after ~2.2 seconds |
| 13 | Demo data | Auto-creates DB, tables and demo account on first run |

### Out of scope (current version)

- Real ATM hardware integration, real cash dispensing, card reading, cheque clearing.
- Fund transfers to other accounts, bill payments, OTP/2FA.
- Admin/staff dashboard, statement PDF export, multi-language UI.
- Production-grade security hardening (rate limiting, account lockout, code signing, TLS).

## 4. Technology Stack

| Layer | Technology (exact versions used) |
|---|---|
| Language | **Oracle JDK 11.0.26** (`java 11.0.26+7-LTS`, `javac 11.0.26`), compiled with `--release 11` |
| GUI | Java Swing / AWT / Java2D custom painting |
| Database | **MySQL Community Server 8.0.46** (portable ZIP instance at `C:\Users\Admin\mysql-portable`) |
| Connectivity | JDBC — `com.mysql:mysql-connector-j:8.0.33` |
| Libraries | `com.toedter:jcalendar:1.4` (date picker), `org.mindrot:jbcrypt:0.4` (PIN hashing) |
| Build | **Apache Maven 3.9.10** (compiler, surefire, shade plugins); dependencies auto-downloaded |
| Testing | JUnit 5 (`junit-jupiter:5.10.2`) — 37 tests (20 unit + 17 integration) |
| Packaging | Maven Shade (fat JAR), **Eclipse Temurin JDK 21.0.13.1+2** `jpackage` (app image + bundled runtime), **.NET Framework 4.8 `csc.exe` 14.8.10001.0** single-file launcher (`ATM.exe`) |
| Scripts | PowerShell 5.1 + `.cmd` wrappers for portable MySQL (config template `scripts/my.ini.template`) |
| Version control (optional) | Git for Windows 2.56.1 |

> Fresh-machine installation steps for all tools are documented in `SETUP_GUIDE.md`.

## 5. System Architecture

The application follows a layered architecture (presentation → service → DAO → database), with model classes shared across layers.

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (prog.ui)"]
        Kiosk["AtmKiosk (JFrame)"]
        Body["KioskBodyPanel + KioskButton"]
        Host["ScreenHost (fade + watermark + overlay)"]
        Screens["BaseScreen subclasses: Login, Signup, Menu, Deposit, Withdrawal, FastCash, Balance, MiniStatement, Pin, CloseAccount, Success, ThankYou, AccountCreated"]
        Overlay["ProcessingOverlay"]
        Kiosk --> Body
        Kiosk --> Host
        Host --> Screens
        Host --> Overlay
    end

    subgraph Service["Service Layer (prog.service)"]
        AtmService["AtmService"]
    end

    subgraph DAO["Data Access Layer (prog.dao)"]
        AccountDao["AccountDao"]
        TransactionDao["TransactionDao"]
    end

    subgraph Model["Model Layer (prog.model)"]
        Account["Account"]
        BankTransaction["BankTransaction (abstract)"]
        DepositTx["DepositTransaction"]
        WithdrawTx["WithdrawalTransaction"]
        TxRecord["TransactionRecord"]
        BankTransaction --> DepositTx
        BankTransaction --> WithdrawTx
    end

    subgraph Infra["Infrastructure (prog.util)"]
        DBConnection["DBConnection"]
        DBInit["DatabaseInitializer"]
        PasswordUtil["PasswordUtil (BCrypt)"]
        ValidationUtil["ValidationUtil"]
        AtmException["AtmException"]
    end

    MySQL[("MySQL 8.0\nbankmanagementsystem")]
    Screens --> AtmService
    AtmService --> AccountDao
    AtmService --> TransactionDao
    AccountDao --> DBConnection
    TransactionDao --> DBConnection
    DBConnection --> MySQL
    DBInit --> DBConnection
    AtmService --> Model
    AtmService --> PasswordUtil
    AtmService --> ValidationUtil
```

### Package structure

| Package | Purpose | Key classes |
|---|---|---|
| `prog` | Entry point | `Main` |
| `prog.model` | Domain data | `Account`, `BankTransaction`, `DepositTransaction`, `WithdrawalTransaction`, `TransactionRecord` |
| `prog.dao` | All SQL/CRUD | `AccountDao`, `TransactionDao` |
| `prog.service` | Business rules & transactions | `AtmService` |
| `prog.util` | Infrastructure helpers | `DBConnection`, `DatabaseInitializer`, `PasswordUtil`, `ValidationUtil`, `AtmException` |
| `prog.ui` | Kiosk UI | `AtmKiosk`, `KioskBodyPanel`, `KioskButton`, `ScreenHost`, `ProcessingOverlay`, `BaseScreen`, `Theme`, `UiScaler`, `SoundPlayer`, `PanelCard`, `PaperPanel`, `ReceiptPanel`, and screen classes |

### Request flow (example: Withdraw)

```mermaid
sequenceDiagram
    actor User
    participant Screen as WithdrawalScreen
    participant Svc as AtmService
    participant Dao as AccountDao / TransactionDao
    participant DB as MySQL
    User->>Screen: Enter amount + press ENTER
    Screen->>Screen: ValidationUtil.parseAmount()
    Screen->>Svc: withdraw(account, amount)
    Svc->>DB: DBConnection.getConnection()
    Svc->>DB: setAutoCommit(false)
    Svc->>Dao: findBalanceForUpdate(conn, accountId)
    Dao->>DB: SELECT balance ... FOR UPDATE
    DB-->>Dao: current balance
    Svc->>Svc: new WithdrawalTransaction(amount).apply(balance)
    Svc->>Dao: updateBalance(conn, accountId, newBalance)
    Svc->>Dao: insert(conn, accountId, "WITHDRAWAL", amount, newBalance)
    Svc->>DB: commit()
    DB-->>Svc: success
    Svc-->>Screen: account balance updated
    Screen->>User: Processing overlay → SuccessScreen
```

If any step fails (insufficient balance, max limit, SQL error), the database transaction is rolled back and the user sees an inline error message.

## 6. Database Design

### ER relationship

```mermaid
erDiagram
    ACCOUNTS ||--o{ TRANSACTIONS : "has"
    ACCOUNTS {
        INT account_id PK
        VARCHAR form_no
        VARCHAR full_name
        VARCHAR card_number UK
        VARCHAR pin_hash
        VARCHAR account_type
        DECIMAL balance
        TIMESTAMP created_at
    }
    TRANSACTIONS {
        INT transaction_id PK
        INT account_id FK
        TIMESTAMP transaction_date
        VARCHAR type
        DECIMAL amount
        DECIMAL balance_after
    }
```

### Table: `accounts`

| Column | Type | Constraints | Notes |
|---|---|---|---|
| `account_id` | INT | PK, AUTO_INCREMENT | Unique account identifier used by transactions |
| `form_no` | VARCHAR(20) | NOT NULL | Application form number (1000–9999 display reference) |
| `full_name` | VARCHAR(100) | NOT NULL | Customer name |
| `father_name` | VARCHAR(100) | NOT NULL | Father's name |
| `dob` | VARCHAR(20) | NOT NULL | Date of birth (`dd/MM/yyyy`) |
| `gender` | VARCHAR(20) | NOT NULL | Male / Female |
| `email` | VARCHAR(100) | NOT NULL | Validated email |
| `marital_status` | VARCHAR(20) | NOT NULL | Married / Unmarried / Other |
| `address` | VARCHAR(200) | NOT NULL | Street address |
| `city` | VARCHAR(50) | NOT NULL | City |
| `pincode` | VARCHAR(10) | NOT NULL | 6-digit PIN code |
| `state` | VARCHAR(50) | NOT NULL | State |
| `religion` | VARCHAR(30) | NULL | KYC detail |
| `category` | VARCHAR(30) | NULL | KYC detail |
| `income` | VARCHAR(30) | NULL | Income range |
| `education` | VARCHAR(50) | NULL | Qualification |
| `occupation` | VARCHAR(50) | NULL | Occupation |
| `pan` | VARCHAR(20) | NULL | PAN number |
| `aadhar` | VARCHAR(20) | NULL | 12-digit Aadhaar number |
| `senior_citizen` | VARCHAR(5) | NULL | Yes / No |
| `existing_account` | VARCHAR(5) | NULL | Yes / No |
| `account_type` | VARCHAR(40) | NOT NULL | Saving / Fixed Deposit / Current / Recurring Deposit |
| `card_number` | VARCHAR(16) | NOT NULL, UNIQUE | Generated 16-digit ATM card number (`5040936...`) |
| `pin_hash` | VARCHAR(255) | NOT NULL | BCrypt hash of the 4-digit PIN (never plain text) |
| `facilities` | VARCHAR(255) | NULL | Comma-separated selected services |
| `balance` | DECIMAL(12,2) | NOT NULL, DEFAULT 0.00 | Current available balance |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Account creation time |

### Table: `transactions`

| Column | Type | Constraints | Notes |
|---|---|---|---|
| `transaction_id` | INT | PK, AUTO_INCREMENT | Transaction identifier |
| `account_id` | INT | NOT NULL, FK → `accounts(account_id)` ON DELETE CASCADE | Owner account |
| `transaction_date` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | When transaction happened |
| `type` | VARCHAR(20) | NOT NULL | `DEPOSIT` or `WITHDRAWAL` |
| `amount` | DECIMAL(12,2) | NOT NULL | Transaction amount |
| `balance_after` | DECIMAL(12,2) | NOT NULL | Balance snapshot after transaction |

### Key design choices

- **Transactions are linked by `account_id`, not by PIN.** Each account has an auto-increment ID and unique card number, so balances and histories cannot mix between users.
- **Single source of PIN hash** in `accounts` (the original project duplicated PIN across three tables).
- **`ON DELETE CASCADE`** removes all transactions when an account is closed — clean Delete behavior.
- **Money is `DECIMAL(12,2)`** — no string/int parsing bugs.
- **`SELECT ... FOR UPDATE`** locks the account row during a transaction to prevent race conditions.
- Schema is defined in `src/main/resources/schema.sql` and auto-created at startup by `DatabaseInitializer`.
- Demo seed account: card `5040936000000001`, PIN `1234`, balance `5000.00`, with one initial `DEPOSIT` transaction.

## 7. Object-Oriented Design

### 7.1 Encapsulation

- `Account` and `TransactionRecord` keep all fields `private`; access is only through getters/setters.
- `AccountDao` and `TransactionDao` hide SQL and JDBC details from the UI.
- `AtmService` hides connection handling, BCrypt hashing and transaction boundaries.
- PIN is never stored in the `Account` object or plain text in DB — only a BCrypt hash exists in MySQL.

### 7.2 Abstraction

| Abstract/contract | Purpose |
|---|---|
| `BaseScreen` (abstract class) | Common screen background gradient, header/footer, status label, keyboard/input hooks (`onEnter`, `onCancel`, `onClear`, `onKeypadDigit`, `onFunctionKey`) |
| `BankTransaction` (abstract class) | Defines contract `getType()` and `apply(currentBalance)` for all transaction types |
| `AtmService` | Public API for the UI: `login`, `registerAccount`, `deposit`, `withdraw`, `getBalance`, `getMiniStatement`, `changePin`, `closeAccount` |
| `BaseScreen` subclasses | Each screen overrides only the hooks it needs |

### 7.3 Inheritance

- All UI screens extend `BaseScreen`: `LoginScreen`, `SignupScreen`, `Signup2Screen`, `Signup3Screen`, `AccountCreatedScreen`, `MenuScreen`, `DepositScreen`, `WithdrawalScreen`, `FastCashScreen`, `BalanceScreen`, `PinScreen`, `CloseAccountScreen`, `MiniStatementScreen`, `SuccessScreen`, `ThankYouScreen`.
- `DepositTransaction` and `WithdrawalTransaction` extend `BankTransaction`.
- `ReceiptPanel` extends `PaperPanel`.
- `KioskButton` extends `JButton` with custom painting.
- `AtmException` extends `RuntimeException`.

### 7.4 Polymorphism

- `AtmService.performTransaction(Account account, BankTransaction transaction)` works with **any** `BankTransaction`. It calls `transaction.getType()` and `transaction.apply(currentBalance)` polymorphically:
  - `DepositTransaction.apply` adds the amount.
  - `WithdrawalTransaction.apply` checks balance and subtracts; its constructor enforces the Rs. 10,000 limit.
- `KioskButton` uses one class with different `Style` values to render physical keys, menu buttons, action buttons and colored keypad buttons differently.
- Screen overrides of `onEnter`, `onCancel`, `onFunctionKey`, `onClear` provide behavior-specific polymorphism to the kiosk input router.

### 7.5 Composition

- `AtmKiosk` composes `ScreenHost`, `KioskBodyPanel`, 8 side `KioskButton`s and 16 keypad buttons.
- `AtmService` composes `AccountDao`, `TransactionDao`, `PasswordUtil`, `ValidationUtil`.
- `ScreenHost` composes the current `BaseScreen`, `ProcessingOverlay` and manual fade/watermark painting.

## 8. CRUD Mapping

| CRUD | ATM Feature | Method / Class |
|---|---|---|
| **Create** | New account (Signup) | `AtmService.registerAccount()` → `AccountDao.insert()` |
| **Create** | Deposit / Withdrawal history | `TransactionDao.insert()` inside `AtmService.performTransaction()` |
| **Read** | Login lookup | `AccountDao.findByCardNumber()` + `findPinHash()` |
| **Read** | Balance Enquiry | `AccountDao.findBalance()` |
| **Read** | Mini Statement | `TransactionDao.findRecentByAccountId()` (latest 10) |
| **Update** | Deposit / Withdraw balance | `AccountDao.updateBalance()` |
| **Update** | PIN Change | `AccountDao.updatePinHash()` (new BCrypt hash) |
| **Delete** | Close Account | `AccountDao.delete()` (transactions cascade) |

## 9. Application Flow

1. **Startup (`Main`)**: `DatabaseInitializer.initialize()` connects to MySQL, creates tables if missing, seeds demo account (if accounts table empty). On failure, shows a clear startup error dialog.
2. **Login**: user enters card & PIN (keyboard or on-screen keypad). `AtmService.login()` fetches account by card number and checks PIN with BCrypt. Successful login opens `MenuScreen`; PIN field is cleared.
3. **Signup**: step 1 builds an `Account` object (no DB write); step 2 fills KYC details; step 3 sets account type/facilities and calls `registerAccount()`, which generates a unique card number + PIN, hashes PIN, and inserts one complete row. A slip screen shows the card/PIN once.
4. **Transactions**: Deposit/Withdrawal/FastCash validate the amount, execute an atomic DB transaction, update the in-memory `Account`, show a processing animation and a success screen with updated balance.
5. **Mini Statement**: fetches latest 10 transactions newest-first and current balance, rendered on a receipt panel.
6. **PIN Change / Close Account**: verify/PIN-check and update hash or delete account with cascade; confirmation screens prevent accidental actions.
7. **Logout**: `ThankYouScreen` clears session by dropping the screen and auto-returns to Login.

## 10. User Interface Design

### Window & Layout (logical 1160 × 900 kiosk, scales to window size)

- **Native resizable window**: standard OS title bar with minimize, maximize/restore (full screen) and close buttons; opens **maximized by default**; drag edges/corners to resize (minimum 920 × 700). `UiScaler` stores each component's logical bounds/font and recalculates them from a uniform scale factor on every resize; custom-painted panels (`KioskBodyPanel`, `ScreenHost`, `BaseScreen`, `SuccessScreen`, `ProcessingOverlay`, `ReceiptPanel`) apply the same scale transform when painting. Letterbox area around the kiosk is filled with dark room shading.
- **Silver brushed-metal body** with highlighted bevels and shadows.
- **Black glass screen** (704 × 616 logical) with inner bezel, subtle reflection and a persistent **DEMO SIMULATION** watermark (diagonal text + corner badge).
- **Date & time inside the screen** top-right corner (date line + live time, green-bordered box, updated every second by `AtmKiosk` → `ScreenHost`), so it never clips against the kiosk frame.
- **Physical side buttons**: 4 left + 4 right (`F1–F8`); labels update per screen (e.g., `WITHDRAW`, `FAST CASH`, `BALANCE`, `MINI STMT`, `DEPOSIT`, `PIN CHANGE`, `CLOSE A/C`, `EXIT`).
- **Keypad below screen**: `1–9`, `*` (backspace), `0`, `#` (Enter/confirm), red **CANCEL**, yellow **CLEAR**, green **ENTER**.
- **Right hardware panel**: RECEIPT plate + slot, CARD plate + reader recess + slot, CASH plate + dispenser, CONTACTLESS pad, small black slot with blinking LED.
- **Header**: logo, "DEV BANK", "ATM · 24/7", "DEMO SIMULATION · EDUCATIONAL PROJECT".
- **Screen footer hint**: `Keypad / keyboard • ENTER = Confirm • CLEAR = Clear • CANCEL = Back • F1–F8 = Side buttons`.

### Animations, sound and feedback

| Effect | Implementation |
|---|---|
| Processing overlay with spinner + progress bar | `ProcessingOverlay` with Swing `Timer` (~25 ms ticks); blocks input by disabling screen components; ignores keypad/side clicks while busy |
| Screen fade transition | `ScreenHost.paintChildren` fade alpha timer (~20 ms ticks) |
| Success check-mark animation | `SuccessScreen` custom `paintComponent` with `Timer` progress (arc sweep + check lines) + success chime |
| Cash dispensing animation | On withdrawal / fast cash, `KioskBodyPanel.startDispensing()` animates banknotes emerging from the CASH slot with green glow for the duration of the overlay |
| Receipt printing animation | `MiniStatementScreen.onShown()` animates `ReceiptPanel.setPrintProgress()` from 0→1 over ~1.1 s (receipt reveals top-to-bottom) with "Printing receipt..." status |
| Synthesized sounds | `SoundPlayer` generates PCM audio in memory (`javax.sound.sampled`): key click, error buzz, success chime, cash dispenser whirr/clicks, deposit counting, receipt printer chatter. No external audio files. Gracefully silent if no audio device; disable with `-DATM_SOUND=false` |
| Button hover/press/flash | `KioskButton` mouse listeners, pressed model state, flash `Timer`, click sound |
| Live clock + blinking LED | `AtmKiosk` timers (1 s clock → `ScreenHost` top-right, 550 ms LED blink) |
| Auto-return Thank You | `ThankYouScreen` one-shot `Timer` (2.2 s) |

### Screens

| Class | Purpose |
|---|---|
| `LoginScreen` | Card/PIN entry, demo hint, clear/sign in/sign up |
| `SignupScreen` / `Signup2Screen` / `Signup3Screen` | 3-step registration with Back/Next and prefill |
| `AccountCreatedScreen` | Paper slip with generated card number and PIN |
| `MenuScreen` | 8 transaction options mapped to side buttons |
| `DepositScreen`, `WithdrawalScreen` | Amount entry with validation and processing animation |
| `FastCashScreen` | 6 quick-amount buttons |
| `BalanceScreen` | Animated-style balance card with fresh DB balance |
| `MiniStatementScreen` + `ReceiptPanel` | Receipt rendering of last 10 transactions |
| `PinScreen` | New PIN + confirm with masked input |
| `CloseAccountScreen` | Step 1 verify PIN → Step 2 confirm permanent deletion |
| `SuccessScreen` | Shared animated success screen with details |
| `ThankYouScreen` | Logout/card collection, auto-return to Login |

## 11. Security Design

| Concern | Implementation |
|---|---|
| SQL injection | Every query uses `PreparedStatement` with `?` placeholders in `AccountDao` and `TransactionDao` |
| PIN confidentiality | PINs are hashed with **BCrypt** (`jbcrypt`, random salt); only hash stored in `accounts.pin_hash`; PIN never passed between screens after login |
| PIN input | Masked `JPasswordField` (`●`), 4-digit numeric filter, cleared after login/processing |
| Input validation | Field-level validation for required fields, email, 6-digit pincode, 12-digit Aadhar, 4-digit PIN, positive amounts, withdrawal max limit, sufficient balance |
| Race conditions | DB transaction + row lock (`SELECT ... FOR UPDATE`) + commit/rollback around balance update/history insert |
| Data integrity | Foreign key + `ON DELETE CASCADE`; unique card numbers; `DECIMAL(12,2)` money |
| Password/database credentials | Configurable via `db.properties` or `ATM_DB_URL`, `ATM_DB_USER`, `ATM_DB_PASSWORD` env vars; local demo defaults `root`/`root` |
| User-visible errors | All expected errors are caught as `AtmException` and shown inline or in dialogs — no stack traces shown to users |
| Demo safety | Persistent "DEMO SIMULATION" watermark, no real banking data/currency |

**Not implemented (production considerations):** login attempt rate limiting/account lockout, encrypted DB connection (`useSSL=false` for local demo), secrets manager, code signing, audit logs, session timeout, CSRF/network security (desktop local app).

## 12. Build, Packaging and Deployment

### Maven build

```powershell
mvn clean package
```

- Tested with **Apache Maven 3.9.10** running on **Oracle JDK 11.0.26**.
- Compiles `src/main/java` with `--release 11` and tests `src/test/java`.
- Produces runnable fat JAR `target\atm-management-system.jar` (includes MySQL driver 8.0.33, JCalendar 1.4, jBCrypt 0.4, icons and `db.properties`).
- Main-Class: `prog.Main`.
- Full fresh-machine installation instructions: `SETUP_GUIDE.md`.

### Portable MySQL (local environment)

- Location: `C:\Users\Admin\mysql-portable` (exact version **MySQL Community Server 8.0.46** ZIP distribution `mysql-8.0.46-winx64.zip`, no admin/service required).
- Config: `my.ini` (template in `scripts\my.ini.template`; port `3306`, bind `127.0.0.1`, data in `data\`, error log in `logs\mysqld.err.log`, `mysql_native_password` auth for compatibility).
- Initialization (fresh PC): extract ZIP, copy `scripts\my.ini.template` to `my.ini`, run `mysqld --defaults-file=... --initialize-insecure --console`, start via script, then set `root`/`root` credentials (commands in `SETUP_GUIDE.md` section 4).
- Scripts in `scripts\`: `start-mysql.*`, `stop-mysql.*`, `mysql-cli.*`.
- Credentials: `root` / `root`. Database `bankmanagementsystem` and tables are auto-created on app start.

### Single-file Windows executable (`ATM.exe`)

The root-level `ATM.exe` is a C# WinForms launcher (`packaging\AtmLauncher.cs`) that embeds a ZIP of the jpackage app image (app JAR + bundled Java runtime) as resource `AtmApp.zip`:

1. **Eclipse Temurin JDK 21.0.13.1+2** (`jpackage 21.0.13.1`; JDK 11 lacks `jpackage`) creates the app image (`ATM.exe` + `app\` + `runtime\`) with modules `java.sql,java.naming,java.desktop,java.logging,java.management`.
2. That image is zipped using .NET `ZipFile.CreateFromDirectory`.
3. **.NET Framework 4.8 `csc.exe` 14.8.10001.0** runs `/target:winexe /win32icon:packaging\atm.ico /resource:atm-app.zip,AtmApp.zip /out:ATM.exe packaging\AtmLauncher.cs` to build the single file.

On first run the launcher extracts to `%LOCALAPPDATA%\DevBankATM\1.1.0` (with `.ready` marker) and starts the bundled `ATM.exe`. Later runs detect the marker and start immediately. The exe is unsigned and carries the `packaging\atm.ico` icon.

### Runtime requirements

- Windows 10/11 x64 for `ATM.exe` (bundled Java 21 runtime included) OR **Oracle JDK 11.0.26 + Maven 3.9.10** to build/run the JAR from source.
- MySQL 8.0.46 running on `127.0.0.1:3306` with user `root` / password `root` (or override via `ATM_DB_URL` / `ATM_DB_USER` / `ATM_DB_PASSWORD` or `src/main/resources/db.properties`).
- Display: works from window 920 × 700; opens maximized by default; optimized for 1920 × 1080.
- Exact fresh setup steps: `SETUP_GUIDE.md`.

## 13. Testing

- **Automated unit tests (20):** `AccountTest` (3), `BankTransactionTest` (8), `PasswordUtilTest` (3), `ValidationUtilTest` (6) — pure logic, run with `mvn test`.
- **Automated integration tests (17):** `AtmServiceIntegrationTest` exercises the complete `AtmService` → DAO → MySQL flow (signup, login, deposit, withdraw, limits, mini statement, PIN change, account isolation, close account/cascade, edge cases) against a temporary `bankmanagementsystem_test` database that is created and dropped automatically. If MySQL is unreachable, these tests are skipped with a clear message; the demo database is never touched.
- **Manual test cases:** 85 documented cases in `TEST_CASES.md` covering startup, login, kiosk controls, window/fullscreen/resize, animations/sounds, signup, deposit, withdrawal, fast cash, balance, mini statement, PIN change, close account, CRUD/security and UX.
- **UI rendering checks:** off-screen Java rendering of Login and Menu screens used to verify the silver kiosk layout, keypad, side buttons, slots and watermark.
- **Total automated suite:** 37 tests, 0 failures (`mvn test`, MySQL running on `127.0.0.1:3306`).

## 14. Improvements Over the Original Repository

| Original issue | Fix in this version |
|---|---|
| String-concatenated SQL (SQL injection) | All `PreparedStatement` with parameters |
| Plain-text PINs stored in 3 tables | Single BCrypt hash in `accounts.pin_hash` |
| Accounts identified by random PIN | `account_id` PK + unique `card_number`; FK in transactions |
| Money stored as VARCHAR/INT, negative amount exploit | `DECIMAL(12,2)`, positive validation, DB transactions + row lock |
| Data saved across 3 partial signup inserts | One final insert of complete `Account`; account object passed through steps |
| PIN change bug (empty PIN allowed, BACK broken) | Validation + `return` on BACK; proper focused-field clear |
| Hardcoded DB credentials, new connection per click | `db.properties` + env overrides, try-with-resources connections |
| No build tool / manual Eclipse setup | Maven build, fat JAR, single-file EXE, scripts |
| Dark-blue generic Swing kiosk | Reference-style silver realistic ATM kiosk with animations and watermark |
| Unused files, old JARs, dead UI code | Cleaned up; unused resources/fields/imports removed |

## 15. Limitations and Future Scope

### Limitations

- MySQL must be running externally; portable instance is not a Windows service and must be started after reboot.
- Kiosk is fixed-size (1160 × 900); on small laptop screens (< 900 px usable height) the bottom may clip.
- `ATM.exe` is unsigned; SmartScreen or Application Control policies may require manual approval.
- No session inactivity timeout, PIN retry lockout, fund transfer, admin panel or statement export yet.
- SQL practice data in `bankmanagementsystem` is demo data; destructive SQL on it deletes ATM records.

### Future enhancements

- Inactivity timeout with countdown and auto-logout.
- PIN attempt limit + temporary lock, old PIN verification on PIN change.
- Account-to-account transfer, bill payment, daily withdrawal limit tracking.
- Printable/PDF receipts and CSV/Excel statement export.
- Admin dashboard for account search, freeze/unfreeze, audit logs.
- First-run DB configuration dialog + bundled installer (WiX / jpackage `--type exe`).
- Additional automated integration tests using Testcontainers/MySQL or H2.
- Internationalisation (English/Hindi), accessibility improvements and code signing.

## 16. Documentation Index

| Document | Purpose |
|---|---|
| `README.md` | Quick start, local setup, build/run, features, documentation links |
| `SETUP_GUIDE.md` | Fresh-machine installation guide (exact versions: JDK 11.0.26, Maven 3.9.10, MySQL 8.0.46, JDK 21 jpackage, csc), build/run steps, troubleshooting |
| `MYSQL_GUIDE.md` | Portable MySQL install/start/stop, SQL console, practice questions, reset/backup |
| `TEST_CASES.md` | Automated + manual test cases, traceability matrix, defect template |
| `PROJECT_DOCUMENTATION.md` | This detailed design/architecture document |
| `src/main/resources/schema.sql` | Reference MySQL schema |
| `scripts/` | Portable MySQL PowerShell/CMD helper scripts |
| `packaging/AtmLauncher.cs` | Source of single-file Windows launcher |

## 17. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| "ATM Startup Error: Could not connect to MySQL..." | MySQL not running / wrong credentials | Run `scripts\start-mysql.cmd`; verify `Test-NetConnection 127.0.0.1 -Port 3306`; check `ATM_DB_*` env vars or `db.properties` |
| "Access denied for user 'root'" | Password mismatch | Use password `root` or update `db.properties` / env vars |
| Port 3306 already in use | Another MySQL instance running | Stop the other MySQL service or change port in `my.ini` + `ATM_DB_URL` |
| `ATM.exe` blocked | Unsigned exe / app control policy | Allow in Windows (More info → Run anyway) or run `java -jar target\atm-management-system.jar` with Oracle JDK 11.0.26 |
| `mvn` not found | Maven not on PATH | Install Apache Maven 3.9.10 and add its `bin` to PATH (see `SETUP_GUIDE.md`) |
| `jpackage` not found | Running on JDK 11 | Install Eclipse Temurin JDK 21.0.13.1+2 for packaging only (JAR works on JDK 11.0.26); see `SETUP_GUIDE.md` |
| Portable MySQL won't start | Check log | `C:\Users\Admin\mysql-portable\logs\mysqld.err.log`; re-run start script |
| Forgot/damaged demo data | Experimented in ATM DB | `DROP DATABASE bankmanagementsystem;` and restart app to recreate demo data |

## 18. References

- [MySQL 8.0 Reference Manual](https://dev.mysql.com/doc/refman/8.0/en/)
- [MySQL Connector/J Documentation](https://dev.mysql.com/doc/connector-j/en/)
- [Java Swing Tutorial](https://docs.oracle.com/javase/tutorial/uiswing/)
- [jBCrypt](https://www.mindrot.org/projects/jBCrypt/)
- [JCalendar](https://toedter.com/jcalendar/)
- [Maven Shade Plugin](https://maven.apache.org/plugins/maven-shade-plugin/)
- [JDK jpackage Tool](https://docs.oracle.com/en/java/javase/21/jpackage/)
