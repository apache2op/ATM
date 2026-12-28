# 🧪 Test Cases — ATM Management System

| Field | Value |
|---|---|
| Project | ATM Management System (Java Swing + MySQL) |
| Version | 1.1.0 |
| Test environment | Windows 11 x64, Oracle JDK 11.0.26, Apache Maven 3.9.10, MySQL 8.0.46 (portable) |
| Application under test | `ATM.exe` (single-file) or `target\atm-management-system.jar` |
| Database | `bankmanagementsystem` on `127.0.0.1:3306` (`root` / `root`) |
| Date prepared | 28 Dec 2026 |

## Test data

| Item | Value |
|---|---|
| Demo card number | `5040936000000001` |
| Demo PIN | `1234` |
| Demo starting balance | Rs. 5,000 |
| Demo account holder | Demo User |
| Sample signup data | Name `Test User`, Father `Test Father`, DOB `01/01/2000`, Gender Male, Email `test@example.com`, Marital Unmarried, Address `Test Address`, City `Pune`, Pin Code `411001`, State `Maharashtra`, Religion Hindu, Category General, Income `<2,50,000`, Education Graduate, Occupation Student, PAN `ABCDE1234F`, Aadhar `123456789012`, Senior Citizen No, Existing Account No, Account Type Saving Account, Facilities ATM Card + Internet Banking |

## How to run the tests

```powershell
# 1. Start portable MySQL (if not already running)
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-mysql.ps1

# 2. Run automated unit + integration tests
mvn test

# 3. Run the application for manual tests
.\ATM.exe
# or
java -jar .\target\atm-management-system.jar
```

> Tip: To test `Close Account` destructively, create a new account via Signup instead of closing the demo account. To restore the demo data at any time, run `DROP DATABASE bankmanagementsystem;` in the MySQL console and restart the app.

---

## 1. Automated unit tests (executed — 20 tests)

Command: `mvn test` — **Result: 37 run, 37 passed, 0 failed, 0 errors, 0 skipped** (20 unit + 17 integration)

| ID | Test class | Test case | Input / action | Expected result | Result |
|---|---|---|---|---|---|
| UT-01 | `BankTransactionTest` | Deposit adds to balance | Deposit 250.50 on balance 1000.00 | New balance 1250.50; type `DEPOSIT` | Passed |
| UT-02 | `BankTransactionTest` | Withdrawal subtracts from balance | Withdraw 300 from balance 1000 | New balance 700; type `WITHDRAWAL` | Passed |
| UT-03 | `BankTransactionTest` | Withdrawal with insufficient balance | Withdraw 300 from balance 100 | Throws `AtmException` ("Insufficient Balance") | Passed |
| UT-04 | `BankTransactionTest` | Withdrawal above limit | Withdraw 10,001 | Throws `AtmException` (max Rs. 10,000) | Passed |
| UT-05 | `BankTransactionTest` | Zero/negative amount rejected | Deposit 0 / -50; withdraw -50 | Throws `IllegalArgumentException` | Passed |
| UT-13 | `BankTransactionTest` | Exact limit and exact balance allowed | Withdraw 10,000 from 10,000; then 10,000 from 9,999.99 | First returns 0; second throws `AtmException` | Passed |
| UT-14 | `BankTransactionTest` | Null amount rejected | `new DepositTransaction(null)` / `WithdrawalTransaction(null)` | Throws `IllegalArgumentException` | Passed |
| UT-15 | `BankTransactionTest` | Decimal precision preserved | Deposit 0.10 on balance 0.20 | New balance 0.30 | Passed |
| UT-06 | `PasswordUtilTest` | PIN hashing and verification | Hash `1234`, verify `1234` / `9999` | Hash ≠ `1234`; correct PIN true; wrong PIN false | Passed |
| UT-07 | `PasswordUtilTest` | Invalid hash handling | Verify with null/invalid hash | Returns false (no crash) | Passed |
| UT-16 | `PasswordUtilTest` | Random salt for same PIN | Hash `1234` twice | Hashes differ; both verify `1234` | Passed |
| UT-08 | `ValidationUtilTest` | Valid amount parsing | `"500"`, `" 500.25 "` | Parses to 500 and 500.25 | Passed |
| UT-17 | `ValidationUtilTest` | Amount boundary values | `"0.01"`, `"999999999.99"` | Parsed successfully | Passed |
| UT-09 | `ValidationUtilTest` | Invalid amount rejected | `""`, null, `0`, `-100`, `abc`, `10.123`, `1000000000` | All throw `AtmException` | Passed |
| UT-10 | `ValidationUtilTest` | PIN format validation | `1234` valid; `123`, `12345`, `12ab`, empty, null invalid | Only 4 digits accepted | Passed |
| UT-11 | `ValidationUtilTest` | Email validation | `user@example.com` vs `not-an-email`/null | True / false | Passed |
| UT-12 | `ValidationUtilTest` | Amount formatting | `500.00`, `500.50`, `1234.5`, `0`, null | `"500"`, `"500.50"`, `"1234.50"`, `"0"`, `"0"` | Passed |
| UT-18 | `AccountTest` | Mask card number | `5040936000000001` | `5040XXXXXXXX0001` | Passed |
| UT-19 | `AccountTest` | Mask missing/short card | null / `12345` | `XXXX` | Passed |
| UT-20 | `AccountTest` | Balance defaults/nulls | New account; setBalance 123.45; setBalance null | 0 → 123.45 → 0 | Passed |

## 2. Automated integration tests (executed — 17 tests, MySQL required)

Class: `prog.service.AtmServiceIntegrationTest` (JUnit 5). It uses a temporary database **`bankmanagementsystem_test`**, recreates tables before each test, seeds the demo account, and drops the test database at the end. The real `bankmanagementsystem` database is never touched. If MySQL is not reachable on `127.0.0.1:3306`, these tests are **skipped** with a message to start MySQL (`scripts\start-mysql.cmd`).

| ID | Test method | Scenario / edge cases verified | Result |
|---|---|---|---|
| IT-04 | `demoAccountIsSeededAndCanLogin` | Demo card + PIN login; balance 5000; 1 initial transaction | Passed |
| IT-05 | `loginRejectsWrongCardPinAndBlankInputs` | Wrong PIN, unknown card, blank/null inputs, SQL-injection strings rejected; card trimmed on login | Passed |
| IT-06 | `registrationGeneratesCardPinAndHashedStorage` | Signup sets accountId, 16-digit card (`5040936…`), 4-digit PIN; DB `pin_hash` is BCrypt (not plain); login succeeds with 0 balance; no transactions | Passed |
| IT-07 | `registrationGeneratesUniqueCardNumbers` | 5 registrations produce 5 unique card numbers | Passed |
| IT-08 | `registrationFailsForInvalidAccountWithoutSaving` | Missing required name → `AtmException`; account count unchanged | Passed |
| IT-09 | `depositUpdatesBalanceAndWritesHistoryRow` | Deposit 1000 → balance 1000; transaction row `DEPOSIT`, amount 1000, `balance_after` 1000, date present | Passed |
| IT-10 | `depositAndWithdrawSupportDecimalAmounts` | Deposit 250.50, withdraw 50.25, deposit 0.10 → 200.35 exactly | Passed |
| IT-11 | `depositRejectsNullOrNonPositiveAmounts` | Null, 0, -0.01, -100 deposits rejected; balance/history unchanged | Passed |
| IT-12 | `withdrawUpdatesBalanceAndWritesHistoryRow` | Deposit 1000 + withdraw 300 → balance 700; latest row `WITHDRAWAL` 300; two records | Passed |
| IT-13 | `withdrawRejectsInsufficientBalanceAndKeepsDataUnchanged` | Balance 500, withdraw 500.01 → "Insufficient Balance"; balance and transaction count unchanged | Passed |
| IT-14 | `withdrawAllowsExactBalanceAndExactLimit` | Deposit and withdraw exactly 10,000 → balance 0; allowed at boundary | Passed |
| IT-15 | `withdrawRejectsAboveLimitAndInvalidAmounts` | 10000.01, 10001, 0, -1, null rejected; balance unchanged | Passed |
| IT-16 | `miniStatementReturnsLatestTenTransactionsNewestFirst` | 12 deposits (1..12) → returns newest 10 amounts 12..3; DB has 12 rows; balance 78 | Passed |
| IT-17 | `pinChangeValidatesInputAndRehashesPin` | Invalid PINs (null, empty, 3/5 digits, letters, spaces) rejected; wrong verifyPin rejected; valid change rehashes with new BCrypt hash; old PIN fails, new PIN works | Passed |
| IT-18 | `accountsRemainIsolatedEvenWhenPinsMatch` | Two accounts changed to same PIN; deposits/histories remain separate; closing one does not affect other | Passed |
| IT-19 | `closeAccountDeletesAccountAndCascadesTransactions` | Close account deletes row and cascades transactions; login fails; balance/deposit on closed account rejected | Passed |
| IT-20 | `operationsRejectMissingOrUnsavedAccount` | All service operations reject unsaved (`accountId = 0`) or null account | Passed |

### Additional manual/environment smoke checks

| ID | Test case | Steps | Expected result | Result |
|---|---|---|---|---|
| SM-01 | Database auto-setup + demo login (real DB) | Start MySQL, run `DatabaseInitializer.initialize()` and `AtmService.login("5040936000000001","1234")` against `bankmanagementsystem` | Tables created; demo account balance 5000.00; login succeeds | Passed (`LOGIN_OK name=Demo User balance=5000.00`, mini statement rows = 1) |
| SM-02 | MySQL unreachable startup message | Stop MySQL, start app | Friendly "ATM Startup Error" dialog (no raw stack trace); app does not hang | Verified in UI run (earlier screenshot) |
| SM-03 | Schema/seed verification | Query `SHOW TABLES; SELECT account_id, full_name, card_number, balance FROM accounts;` | `accounts`, `transactions`; one demo row with card `5040936000000001`, balance `5000.00` | Passed |

---

## 3. Manual functional test cases (UI + database)

Result column is left for the tester. Mark **Pass** / **Fail** and add defect notes.

### 3.1 Startup and database

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-01 | App starts with MySQL running | Start MySQL via `scripts\start-mysql.cmd`; run `ATM.exe` | Silver ATM kiosk window opens centered; LoginScreen displayed; clock updates; LED blinks |
| TC-02 | App starts with MySQL stopped | Stop MySQL; run `ATM.exe` | Error dialog says could not connect to MySQL and suggests checking MySQL / `db.properties` |
| TC-03 | First run creates database and demo data | Delete `bankmanagementsystem` DB; start app; login with demo card/PIN | DB and tables recreated; demo account works with Rs. 5,000 balance |
| TC-04 | Watermark visible | Visit every screen | "DEMO SIMULATION" watermark/badge visible on screen, kiosk header and receipts; no screen looks like a real bank |

### 3.2 Login screen

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-05 | Valid demo login | Enter `5040936000000001` and PIN `1234`; press ENTER or SIGN IN | Processing overlay "Verifying card & PIN..." shows (~0.7s), then main menu opens with welcome message and masked card |
| TC-06 | Wrong PIN | Enter valid card + wrong PIN `0000`; press SIGN IN | Inline error "Incorrect Card Number or PIN"; PIN field cleared and focused; user stays on Login |
| TC-07 | Unknown card | Enter `5040936000000002` + `1234` | Same "Incorrect Card Number or PIN" error; no login |
| TC-08 | Empty/short card or PIN | Leave card blank or enter fewer than 16 digits and press ENTER | Error "Please enter a 16-digit Card Number" (or 4-digit PIN message); no DB call |
| TC-09 | Card field length/digit filter | Try typing letters or more than 16 digits in card field; more than 4 digits in PIN | Non-digits rejected; max lengths enforced; PIN displayed as `●` dots |
| TC-10 | CLEAR and CANCEL | Type values; press CLEAR; then press CANCEL | CLEAR clears focused field; CANCEL clears both fields and resets status/focus |
| TC-11 | Login via `#` and side buttons | Enter card/PIN using physical keypad; press `#` or right side SIGN IN button | Same result as SIGN IN button / ENTER |
| TC-12 | Backspace via `*` | Type card digits; press keypad `*` | Last digit removed; field stays focused |

### 3.3 Kiosk controls and animations

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-13 | On-screen keypad typing | Click in card/amount/PIN field; press keypad digits | Digits are appended to focused field; button flashes briefly |
| TC-14 | Side buttons and F1–F8 | On Login and Menu, check side button labels; press them / F1–F8 | Enabled buttons perform the labelled action; disabled/blank buttons do nothing |
| TC-15 | Screen transition animation | Navigate Login → Menu → Deposit → Back | Short fade transition on each screen change |
| TC-16 | Processing overlay blocks input | Trigger login or withdrawal; during overlay press keypad/side buttons | Input ignored while processing; overlay shows spinner + progress bar |
| TC-17 | Success animation | Complete a deposit/withdrawal/PIN change | Success screen animates green check mark; details show amount and updated balance |
| TC-18 | Exit / Thank You auto-return | On Menu press EXIT (or right side EXIT / CANCEL) | Thank You screen shows ~2.2s ("Please collect your card"), then returns to Login automatically |
| TC-19 | Screen fit | Run on ≥ 1920×1080 display (minimum width 1160, height 900) | Whole kiosk visible and centered within work area; no cut-off buttons |

### 3.4 Signup flow (Create)

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-20 | Open signup | Click NEW ACCOUNT / SIGN UP (or side SIGN UP) | Signup step 1 of 3 opens; Form No. generated |
| TC-21 | Required fields validation | On step 1 press NEXT with missing name/father/DOB/gender/email/marital/address/city/state | Specific inline error for the first missing/invalid field; stays on step 1 |
| TC-22 | Email and pin code validation | Enter invalid email `abc`, pin code `12345` | Errors: valid Email Address / 6-digit Pin Code |
| TC-23 | Valid step 1 → step 2 | Fill all fields validly, select Male and Unmarried; press NEXT | Step 2 opens with Form No. same as step 1 |
| TC-24 | Back preserves page 1 data | On step 2 press ← BACK | Step 1 opens prefilled with previously entered values |
| TC-25 | Step 2 validation | Leave PAN/Aadhar/radios missing or Aadhar not 12 digits; press NEXT | Errors for PAN, 12-digit Aadhar, Senior Citizen or Existing Account; stays on step 2 |
| TC-26 | Valid step 2 → step 3 | Enter PAN, 12-digit Aadhar, select both radios; NEXT | Step 3 opens |
| TC-27 | Step 3 validation | Press SUBMIT without account type, or uncheck declaration | Error "Please select an Account Type" / "Please accept the declaration to continue" |
| TC-28 | Back from step 3 | Press ← BACK | Step 2 opens with previous values prefilled |
| TC-29 | Successful account creation | Select Saving Account + facilities + declaration; SUBMIT | Processing overlay "Creating your account..."; paper slip displays 16-digit card (starts `5040936`) and 4-digit PIN; DB has new row in `accounts` with balance 0 |
| TC-30 | Account slip actions | On Account Created screen click MAIN MENU / FIRST DEPOSIT | Opens Menu / Deposit screen for the new account |
| TC-31 | Cancel signup | On step 1 click CANCEL; or press hardware CANCEL on any signup step | Returns to Login; no `accounts` row was inserted |
| TC-32 | Duplicate card numbers prevented | Create two accounts | Different unique 16-digit card numbers generated |

### 3.5 Menu and Deposit

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-33 | Menu options | On Menu click each option / use side buttons | Correct screen opens for Withdraw, Fast Cash, Balance, Mini Statement, Deposit, PIN Change, Close Account, Exit |
| TC-34 | Deposit valid amount | Menu → Deposit → type `1000` → DEPOSIT or ENTER | Processing "Counting & accepting cash..."; success screen shows "Amount Deposited: Rs 1000" and updated balance; `transactions` gets `DEPOSIT` row |
| TC-35 | Deposit blank/zero | Leave amount empty or type `0`; press DEPOSIT | Error "Please enter the amount" / "Amount must be greater than 0"; no DB change |
| TC-36 | Deposit non-digit input | Try letters/symbols in amount field | Input rejected/stripped by digit filter |
| TC-37 | Deposit BACK | Enter amount, press BACK | Returns to Menu without any DB change |

### 3.6 Withdrawal

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-38 | Withdraw valid amount | Menu → Withdraw → enter `500` → WITHDRAW | Processing "Dispensing cash... Rs 500"; success screen "CASH DISPENSED" with amount and new balance; `transactions` gets `WITHDRAWAL` row |
| TC-39 | Withdraw more than balance | Enter amount greater than current balance | Inline error "Insufficient Balance"; no DB change |
| TC-40 | Withdraw above max limit | Enter `10001` (or 100000) | Inline error mentioning maximum withdrawal Rs. 10000; no DB change |
| TC-41 | Withdraw zero/blank | Enter `0` or leave blank; WITHDRAW | Validation error; stays on screen; no DB change |
| TC-42 | Withdraw BACK | Press BACK | Returns to Menu; no DB change |

### 3.7 Fast Cash

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-43 | Fast cash valid | Menu → Fast Cash → click `Rs 100` | Dispense animation then "CASH DISPENSED"; balance reduced by 100; one `WITHDRAWAL` row added |
| TC-44 | Fast cash insufficient balance | Set balance lower than selected amount (e.g., balance 50, click Rs 500) | Error "Insufficient Balance"; stays on Fast Cash |
| TC-45 | Fast cash limit button | Click `Rs 10000` with sufficient balance | Allowed (equals max limit); balance reduced by 10,000 |
| TC-46 | Fast cash BACK | Click BACK / side BACK | Returns to Menu without change |

### 3.8 Balance Enquiry

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-47 | Balance display | Menu → Balance Enquiry | Shows fresh balance from DB in large green text, masked card and customer name |
| TC-48 | Balance updates after transactions | Deposit 100, return to Menu, open Balance | Balance increased by 100 |
| TC-49 | Balance exit | Press MAIN MENU / EXIT / BACK | Goes to Menu / Thank You / Menu respectively |

### 3.9 Mini Statement

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-50 | Statement with transactions | Perform deposit + withdrawal, then open Mini Statement | Receipt shows masked card, current date/time, last 10 transactions newest first with date/time, type, amount; available balance at bottom; demo watermark footer |
| TC-51 | Statement limit | Create more than 10 transactions, open Mini Statement | Only the latest 10 transactions displayed |
| TC-52 | Empty statement | Sign up a new account (0 transactions) → Mini Statement | Receipt shows "No transactions found" and balance Rs 0 |
| TC-53 | Statement navigation | Press MAIN MENU / EXIT / BACK | Navigates correctly; no data changed |

### 3.10 PIN Change (Update)

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-54 | Change PIN successfully | Menu → PIN Change → new PIN `5678`, re-enter `5678` → CHANGE PIN | Processing "Updating your PIN..."; success "PIN CHANGED"; DB `pin_hash` updated (still BCrypt, not `5678`) |
| TC-55 | New PIN works, old fails | After TC-54 logout, try login with old PIN `1234`, then with `5678` | Old PIN rejected; new PIN logs in |
| TC-56 | PIN mismatch | Enter `5678` and `5679`; CHANGE PIN | Error "Entered PIN does not match"; no DB change |
| TC-57 | Invalid/empty PIN | Leave fields empty or enter fewer than 4 digits; CHANGE PIN | Error "PIN must be exactly 4 digits"; no empty/partial PIN can be set |
| TC-58 | PIN change BACK | Enter mismatched PINs; press BACK | Returns to Menu without error or change (BACK works regardless of field values) |

### 3.11 Close Account (Delete)

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-59 | Wrong PIN at close account | Menu → Close Account → enter wrong PIN → VERIFY PIN | Error "Incorrect PIN"; stays on step 1; account intact |
| TC-60 | Short/empty PIN | Enter fewer than 4 digits | Error "Please enter your 4-digit PIN" |
| TC-61 | Verify correct PIN | Enter correct PIN → VERIFY PIN | Confirmation step appears with warning "This action cannot be undone..." |
| TC-62 | Go back preserves account | On confirmation step click GO BACK or hardware CANCEL | Returns to Menu; account still exists and can log in |
| TC-63 | Confirm deletion | Click CLOSE ACCOUNT PERMANENTLY | Processing "Closing your account..."; returns to Login; `accounts` row deleted; related `transactions` rows deleted by cascade; login with that card fails |
| TC-64 | Login after deletion | Try old card/PIN | "Incorrect Card Number or PIN" |

### 3.12 Database, CRUD and security

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-65 | Full signup stored correctly | Complete signup; query `SELECT * FROM accounts WHERE card_number=...` | All personal/KYC/account/facility fields saved; `balance=0.00`; `pin_hash` begins with `$2a$` (BCrypt) |
| TC-66 | Transaction history consistency | Deposit 500 then withdraw 200; query transactions | Two rows for account with correct type, amount, `balance_after`; account balance matches latest |
| TC-67 | SQL injection attempt in login | Try card/PIN with quotes/SQL fragments like `' OR '1'='1` | Filter strips non-digits / PreparedStatement prevents bypass; login fails |
| TC-68 | Apostrophe in signup text | Sign up with name `O'Brien` | Insert succeeds and name stored exactly (no SQL error) |
| TC-69 | PIN never stored in plain text | Query `accounts.pin_hash` for demo and new accounts | Only BCrypt hashes stored; plain PIN `1234`/new PIN not present |
| TC-70 | No shared-PIN data leak | Create two accounts; withdraw/deposit on one only; check other's balance/history | Balances/transactions are isolated by `account_id` (not by PIN) |
| TC-71 | Invalid env credentials | Set wrong `ATM_DB_PASSWORD`, launch app | Friendly startup error dialog; no partial tables created |
| TC-72 | Account creation failure handling | Make MySQL unreachable before signup submit | Inline error shown on signup page; no crash/stack trace |

### 3.13 Accessibility / UX checks

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-73 | Keyboard navigation | Use Tab between fields, type text, Enter, Esc | Text fields focus visibly; Enter triggers field/confirm action; Esc cancels/back |
| TC-74 | Focus not stolen by keypad | Click keypad digits while typing in field | Focus stays in the field; appended digits visible |
| TC-75 | Masked PIN display | Type PIN on Login, PIN change, Close account | Shows dots (`●`), never characters |
| TC-76 | Error/status messages | Trigger validation errors | Red inline status message appears above footer hint; success messages green; no raw stack traces |
| TC-77 | Demo hint visibility | Open Login screen | Demo card/PIN hint shown below PIN (educational demo) |

### 3.14 Window controls, animations and sounds

| ID | Test case | Steps | Expected result |
|---|---|---|---|
| TC-78 | Native window buttons | Start app; inspect top-right of window title bar | Minimize, maximize/restore and close buttons work like a normal window; close exits the app |
| TC-79 | Opens full screen by default | Start app without resizing | Window starts maximized (full-screen work area); maximize/restore button toggles back to a floating window |
| TC-80 | Mouse resize + UI scaling | Restore window; drag edges/corners to make it larger and smaller (e.g., ~1400×900 and near 920×700) | Kiosk body, screen, text, buttons, keypad, side buttons and hardware all scale proportionally, stay centered and remain clickable; no clipping/overlap |
| TC-81 | Resize during a screen | On Deposit/Withdrawal/Mini Statement screens resize the window | Fields, buttons, receipt/overlay re-scale and remain aligned; focused input still works |
| TC-82 | Date/time inside screen | Observe top-right of the black screen on every screen | Date and time shown inside a green-bordered box inside the screen; updates every second; never clipped by window/bezel frame |
| TC-83 | Cash dispensing animation + sound | Withdraw Rs 500 (or Fast Cash Rs 500) | Processing overlay "Dispensing cash... Rs 500"; CASH slot glows green and banknotes emerge/stack in the slot; mechanical dispenser sound plays; then success screen with chime |
| TC-84 | Receipt printing animation + sound | Open Mini Statement | Status "Printing receipt..." shows; receipt paper reveals from top to bottom over ~1.1 s; printer chatter sound plays; ends with beep and full receipt (card masked, transactions, balance, demo watermark footer) |
| TC-85 | General sound feedback | Click buttons/keypad, trigger a validation error, complete a deposit | Short click on button presses; low error buzz on validation errors; counting sound during deposit processing; success chime on success screen. `-DATM_SOUND=false` starts the JAR silently |

---

## 4. Requirement traceability matrix

| Requirement | Covering test cases |
|---|---|
| FR-01 Login with Card + PIN | TC-05–TC-12, TC-67, TC-69, UT-06, UT-07 |
| FR-02 Signup (3-step, card & PIN generation) | TC-20–TC-32, TC-65, TC-68, IT-06–IT-08, SM-01 |
| FR-03 Balance Enquiry | TC-47–TC-49 |
| FR-04 Deposit | TC-34–TC-37, UT-01, UT-08, UT-09 |
| FR-05 Withdraw with limit & balance check | TC-38–TC-42, UT-02–UT-05 |
| FR-06 Fast Cash | TC-43–TC-46 |
| FR-07 Mini Statement | TC-50–TC-53 |
| FR-08 PIN Change | TC-54–TC-58, UT-06, UT-10 |
| FR-09 Close Account (Delete) | TC-59–TC-64, TC-70 |
| FR-10 Kiosk UI + window controls + animations + sounds + watermark | TC-01, TC-04, TC-13–TC-19, TC-73–TC-85 |
| FR-11 MySQL CRUD + data integrity | IT-04–IT-20, SM-01–SM-03, TC-65, TC-66, TC-70–TC-72 |
| FR-12 Security (BCrypt, PreparedStatement) | TC-67–TC-69, UT-06, UT-07, UT-16, IT-05, IT-06, IT-17 |

## 5. Execution summary

| Test suite | Count | Passed | Failed | Notes |
|---|---|---|---|---|
| Automated unit tests (`mvn test`) | 20 | 20 | 0 | `AccountTest` 3, `BankTransactionTest` 8, `PasswordUtilTest` 3, `ValidationUtilTest` 6 |
| Automated integration tests (`mvn test`, MySQL) | 17 | 17 | 0 | `AtmServiceIntegrationTest` — temporary `bankmanagementsystem_test` DB, auto-dropped |
| Environment smoke checks | 3 | 3 | 0 | Real demo DB auto-creation + demo login verified headlessly; startup error dialog observed |
| Manual UI/functional cases | 85 | — | — | Ready to execute using this document |

## 6. Defect report template

```text
Defect ID:
Test case ID:
Title:
Severity: Critical / High / Medium / Low
Environment: Windows 11, JDK 11, MySQL 8.0.46, ATM.exe v1.1.0
Preconditions:
Steps to reproduce:
1.
2.
Expected result:
Actual result:
Screenshot / log:
```
