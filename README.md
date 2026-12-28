# 💳 ATM Management System

A beginner-friendly **Java Swing + MySQL** ATM simulation with a realistic silver ATM kiosk UI. It was built to demonstrate **CRUD operations** and **OOP concepts** (Encapsulation, Abstraction, Inheritance, Polymorphism) using JDBC, `PreparedStatement`, BCrypt PIN hashing and database transactions.

> ⚠️ **Educational demo only** — every screen shows a **DEMO SIMULATION** watermark. No real bank, cards, currency or customer data are involved.

| Login screen | Main menu |
|---|---|
| ![Login screen](docs/screenshots/login-screen.png) | ![Main menu](docs/screenshots/menu-screen.png) |

## 📖 About the Project

The application simulates an ATM kiosk inside a single fixed-size window:

- Silver brushed-metal body with a recessed black glass screen
- 4 physical side buttons on each side of the screen (`F1–F8` shortcuts)
- On-screen keypad below the screen: `0–9`, `*` (backspace), `#` (Enter), red **CANCEL**, yellow **CLEAR**, green **ENTER**
- Right-side hardware: receipt slot, card reader, cash dispenser, contactless pad and blinking LED
- **Normal resizable window**: native minimize / maximize-restore / close buttons, opens **maximized (full screen) by default**, drag window edges/corners to resize — the whole kiosk scales proportionally and stays interactive
- **Date & time inside the screen** (top-right corner, updating every second)
- **Animations with sound**: processing spinner/progress, screen fade transitions, animated success check mark, button click/key sounds, error buzz, success chime, **cash-dispensing animation** (banknotes emerging from the cash slot), **receipt printing animation** (receipt reveals top-to-bottom with printer chatter), deposit counting sound, live clock and blinking LED
- Persistent **DEMO SIMULATION** watermark overlay, kiosk header alert and receipt footer

### Features

- 🔐 **Login** with 16-digit card number + 4-digit PIN (BCrypt-verified)
- 🆕 **3-step Signup** (personal details → KYC details → account type/facilities) that saves once at the end and generates a unique card number + PIN
- 💰 **Balance Enquiry**
- ➕ **Deposit** money
- ➖ **Withdraw** money (max Rs. 10,000 per transaction, insufficient-balance check)
- ⚡ **Fast Cash** (Rs 100 / 500 / 1000 / 2000 / 5000 / 10000)
- 📄 **Mini Statement** (latest 10 transactions on a paper receipt)
- 🔑 **PIN Change**
- 🗑️ **Close Account** (two-step: verify PIN → confirm permanent deletion; transactions cascade)
- 🚪 **Exit / Logout** with thank-you screen and auto-return to Login

## 🛠️ Tech Stack

| Layer | Technology (exact versions used) |
|---|---|
| Language | **Java 11 — Oracle JDK 11.0.26** (`java 11.0.26+7-LTS`, `javac 11.0.26`), compiled with `--release 11` |
| GUI | Java Swing / Java2D custom painting |
| Database | **MySQL Community Server 8.0.46** (portable ZIP, `127.0.0.1:3306`, `root`/`root`) |
| Connectivity | JDBC — `com.mysql:mysql-connector-j:8.0.33` (auto-downloaded by Maven) |
| Libraries | `com.toedter:jcalendar:1.4` (date picker), `org.mindrot:jbcrypt:0.4` (PIN hashing) |
| Build | **Apache Maven 3.9.10** (compiler, surefire, shade plugins) |
| Tests | JUnit Jupiter 5.10.2 — **37 automated tests** (20 unit + 17 MySQL integration) |
| Packaging | Fat JAR + single-file `ATM.exe` — built with **Eclipse Temurin JDK 21.0.13.1+2** (`jpackage 21.0.13.1`) and **.NET Framework 4.8 `csc.exe` 14.8.10001.0** |

## 📁 Project Structure

```text
ATM/
├── ATM.exe                              # Single-file Windows exe (app + bundled Java runtime)
├── README.md                            # This file
├── SETUP_GUIDE.md                       # Fresh-machine install guide (exact versions & steps)
├── MYSQL_GUIDE.md                       # Portable MySQL + SQL practice guide
├── PROJECT_DOCUMENTATION.md             # Detailed architecture/design documentation
├── TEST_CASES.md                        # Automated + manual test cases (85 manual cases)
├── pom.xml                              # Maven build file
├── packaging/
│   ├── atm.ico                          # Windows app icon
│   └── AtmLauncher.cs                   # Single-file self-extracting launcher source
├── scripts/
│   ├── start-mysql.cmd / .ps1           # Start portable MySQL
│   ├── stop-mysql.cmd / .ps1            # Stop portable MySQL
│   ├── mysql-cli.cmd / .ps1             # Open SQL practice console
│   └── my.ini.template                  # Portable MySQL config template for fresh installs
├── docs/
│   └── screenshots/                     # Login + menu screenshots
├── src/
│   ├── main/java/prog/
│   │   ├── Main.java                    # Entry point
│   │   ├── model/                       # Account, BankTransaction, DepositTransaction, ...
│   │   ├── dao/                         # AccountDao, TransactionDao (CRUD SQL)
│   │   ├── service/                     # AtmService (business rules + transactions)
│   │   ├── util/                        # DBConnection, DatabaseInitializer, BCrypt, validation
│   │   └── ui/                          # AtmKiosk, screens, theme, animations
│   ├── main/resources/
│   │   ├── db.properties                # MySQL URL / user / password
│   │   ├── schema.sql                   # Reference SQL schema
│   │   └── icons/logo.jpg               # Kiosk logo/app icon
│   └── test/java/prog/                  # JUnit tests
└── LICENSE
```

## 🧰 Fresh Machine Setup — Exact Tools & Versions

If you are setting up on a new Windows PC, install these exact tested versions. Full copy-paste instructions and troubleshooting are in **[SETUP_GUIDE.md](SETUP_GUIDE.md)**.

| Tool | Exact version | Needed for |
|---|---|---|
| **Oracle JDK 11** | `11.0.26` (`java 11.0.26+7-LTS`, `javac 11.0.26`) | Building and running from source/JAR (`mvn test`, `java -jar`) |
| **Apache Maven** | `3.9.10` | Build and test (`mvn clean package`) |
| **MySQL Server (portable ZIP)** | `8.0.46` (`mysql-8.0.46-winx64.zip`) | Database on `127.0.0.1:3306`, user `root`, password `root` |
| Maven dependencies | `mysql-connector-j 8.0.33`, `jcalendar 1.4`, `jbcrypt 0.4`, `junit-jupiter 5.10.2` | Auto-downloaded by Maven |
| PowerShell | Windows PowerShell 5.1 (built in) | MySQL helper scripts |
| Git (optional) | Git for Windows `2.56.1` | Clone / push (ZIP download also works) |
| Temurin JDK 21 (optional) | `21.0.13.1+2` (`jpackage 21.0.13.1`) | Only to rebuild `ATM.exe` |
| .NET Framework `csc.exe` (optional) | `14.8.10001.0` (built into Windows 11) | Only to compile the single-file launcher |

> **To just run the app:** `ATM.exe` already includes a bundled Java 21 runtime. On a fresh PC you only need **portable MySQL 8.0.46** running — no Java or Maven required unless you want to build from source.

### Install steps at a glance

**0) Get the project** (all commands below assume you are in the project folder):

```powershell
git clone https://github.com/apache2op/ATM.git D:\git\ATM
cd D:\git\ATM
```

*(Or download the ZIP from GitHub and extract it; Git 2.56.1 optional.)*

**1) Java 11 (Oracle JDK 11.0.26)** — install `jdk-11.0.26_windows-x64_bin.exe` from the [Oracle JDK 11 archive](https://www.oracle.com/java/technologies/javase/jdk11-archive-downloads.html) (default path `C:\Program Files\Java\jdk-11`), then:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-11"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
[Environment]::SetEnvironmentVariable("JAVA_HOME", $env:JAVA_HOME, "User")
java -version    # should show 11.0.26
javac -version   # should show javac 11.0.26
```

**2) Apache Maven 3.9.10** — download `apache-maven-3.9.10-bin.zip` from the [Apache archive](https://archive.apache.org/dist/maven/maven-3/3.9.10/binaries/apache-maven-3.9.10-bin.zip), extract to `C:\tools\apache-maven-3.9.10`, then:

```powershell
$env:MAVEN_HOME = "C:\tools\apache-maven-3.9.10"
$env:Path = "$env:MAVEN_HOME\bin;$env:Path"
[Environment]::SetEnvironmentVariable("MAVEN_HOME", $env:MAVEN_HOME, "User")
mvn -v           # Apache Maven 3.9.10, Java version: 11.0.26
```

**3) Portable MySQL 8.0.46** (from project folder `D:\git\ATM`):

```powershell
$mysqlHome = "C:\Users\Admin\mysql-portable"
New-Item -ItemType Directory -Force -Path $mysqlHome | Out-Null
curl.exe -L --fail -o "$env:TEMP\mysql-8.0.46-winx64.zip" "https://cdn.mysql.com/Downloads/MySQL-8.0/mysql-8.0.46-winx64.zip"
Expand-Archive "$env:TEMP\mysql-8.0.46-winx64.zip" -DestinationPath $mysqlHome -Force
Rename-Item "$mysqlHome\mysql-8.0.46-winx64" "mysql"
New-Item -ItemType Directory -Force -Path "$mysqlHome\data","$mysqlHome\logs" | Out-Null
Copy-Item ".\scripts\my.ini.template" "$mysqlHome\my.ini"

# Initialize once (creates root@localhost with empty password)
& "$mysqlHome\mysql\bin\mysqld.exe" --defaults-file="$mysqlHome\my.ini" --initialize-insecure --console

# Start server using the project script
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-mysql.ps1

# Set root password to "root" for the app (once)
& "$mysqlHome\mysql\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root --skip-password -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root'; CREATE USER IF NOT EXISTS 'root'@'127.0.0.1' IDENTIFIED WITH mysql_native_password BY 'root'; GRANT ALL PRIVILEGES ON *.* TO 'root'@'127.0.0.1' WITH GRANT OPTION; FLUSH PRIVILEGES;"

# Verify
& "$mysqlHome\mysql\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root -proot -e "SELECT VERSION();"   # 8.0.46
```

> Using a different folder/username than `C:\Users\Admin\mysql-portable`? Edit the paths in `my.ini` and `$MySqlHome` at the top of `scripts\start-mysql.ps1`, `stop-mysql.ps1`, `mysql-cli.ps1`.

**4) Build and run** (from project folder, with MySQL running):

```powershell
mvn clean package                             # 37 tests pass, creates target\atm-management-system.jar
java -jar target\atm-management-system.jar    # run via JDK 11
# OR double-click ATM.exe (bundled runtime, no Java needed)
```

Full detailed steps, optional EXE rebuild with Temurin JDK 21 + `csc.exe`, checklist and troubleshooting: **[SETUP_GUIDE.md](SETUP_GUIDE.md)**.

## 🚀 Run Locally — Quick Start (Windows, this machine)

> **Portable MySQL is already installed** at `C:\Users\Admin\mysql-portable` (MySQL 8.0.46, `root` / `root`, port `3306`). MySQL runs as a normal background program (no Windows service/admin needed), so it must be started again after a PC restart.

### Step 1 — Start MySQL

Double-click **`scripts\start-mysql.cmd`**, or run from `D:\git\ATM`:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-mysql.ps1
```

Expected output:

```text
Starting portable MySQL...
MySQL is running.
  Host: 127.0.0.1   Port: 3306   User: root   Password: root
```

### Step 2 — Run the ATM app

**Easiest:** double-click **`ATM.exe`** in the main folder (`D:\git\ATM\ATM.exe`).

- Single self-contained file (~31 MB) with bundled Java runtime — no Java installation needed.
- First run extracts to `%LOCALAPPDATA%\DevBankATM\1.1.0` (few seconds), then opens the kiosk. Later runs are immediate.
- If Windows SmartScreen appears: **More info → Run anyway** (exe is unsigned).

**Or run from source / JAR (needs Oracle JDK 11.0.26 + Maven 3.9.10 — see [SETUP_GUIDE.md](SETUP_GUIDE.md)):**

```powershell
mvn clean package
java -jar target\atm-management-system.jar
```

### Step 3 — Login with demo account

| Field | Value |
|---|---|
| Card Number | `5040936000000001` |
| PIN | `1234` |
| Balance | Rs. 5,000 |

On first run the app automatically creates the **`bankmanagementsystem`** database, the `accounts` and `transactions` tables, and this demo account. You can also sign up a new account from the login screen.

### Step 4 — Stop MySQL when finished (optional)

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\stop-mysql.ps1
```

or double-click `scripts\stop-mysql.cmd`.

## 🖥️ Using the ATM Kiosk

| Control | Action |
|---|---|
| On-screen keypad `0–9` | Types digits into the focused field |
| `*` | Backspace / delete last digit |
| `#` | Enter / confirm |
| Red `CANCEL` / `Esc` | Cancel or go back |
| Yellow `CLEAR` | Clear current field |
| Green `ENTER` / `Enter` key | Confirm current step |
| Side buttons (4 left + 4 right) / `F1–F8` | Screen-specific options shown on the buttons |
| Mouse clicks | Click any on-screen menu/action button |
| Mouse + keyboard | Text fields work normally (e.g., names/address on signup) |
| Native title bar | Minimize, maximize/restore (full screen) and close buttons at the top-right |
| Resize window | Drag any window edge/corner with the mouse; kiosk artwork and controls rescale (minimum 920 × 700) |
| Window start | Opens maximized/full screen by default |

> The kiosk scales to any window size (minimum 920 × 700, optimized for 1920 × 1080). Sounds are on by default; run with `java -DATM_SOUND=false -jar target\atm-management-system.jar` for silent mode.

## 🗄️ Running with Your Own MySQL (Fresh Machine)

If you are on another PC without the portable MySQL setup:

1. Install MySQL Server 8.x (and optionally MySQL Workbench).
2. Start MySQL on `localhost:3306`.
3. Configure credentials in either way:
   - Edit `src/main/resources/db.properties` (`db.user`, `db.password`, `db.url`), **or**
   - Set environment variables before launching:
     ```powershell
     $env:ATM_DB_USER = "root"
     $env:ATM_DB_PASSWORD = "your-password"
     $env:ATM_DB_URL  = "jdbc:mysql://localhost:3306/bankmanagementsystem?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
     .\ATM.exe
     ```
4. Start the app — it creates the database, tables and demo account automatically. Manual schema is also in `src/main/resources/schema.sql`.

For setting up the portable MySQL again (or SQL practice), see **[MYSQL_GUIDE.md](MYSQL_GUIDE.md)**.

## 🧪 Run Tests

```powershell
mvn test
```

Expected: **37 tests, 0 failures** (start MySQL first):

- **20 unit tests** — `AccountTest` (3), `BankTransactionTest` (8), `PasswordUtilTest` (3), `ValidationUtilTest` (6)
- **17 integration tests** — `AtmServiceIntegrationTest` runs signup/login/deposit/withdraw/mini-statement/PIN-change/close-account flows against a temporary `bankmanagementsystem_test` database (created and dropped automatically; demo data is never touched). If MySQL is not running these are skipped with a clear message.

See **[TEST_CASES.md](TEST_CASES.md)** for all automated test details and 85 manual UI/database/security test cases.

## 🧠 OOP Concepts in the Code

| Concept | Where to find it |
|---|---|
| **Encapsulation** | `model.Account`, `model.TransactionRecord` (private fields + getters/setters); `dao.AccountDao`/`TransactionDao` hide SQL; PIN stored only as BCrypt hash |
| **Abstraction** | `ui.BaseScreen` abstract parent for all screens; `model.BankTransaction` abstract transaction contract; `service.AtmService` hides JDBC/hashing/transaction handling |
| **Inheritance** | All screens extend `BaseScreen`; `DepositTransaction` & `WithdrawalTransaction` extend `BankTransaction`; `ReceiptPanel` extends `PaperPanel`; `KioskButton` extends `JButton` |
| **Polymorphism** | `AtmService.performTransaction(Account, BankTransaction)` calls overridden `apply(balance)` and `getType()` for both deposit and withdrawal; screens override `onEnter`/`onCancel`/`onFunctionKey` hooks |

## 🔁 CRUD Mapping

| CRUD | ATM Feature | Code |
|---|---|---|
| **Create** | Signup creates account | `AccountDao.insert(...)` |
| **Create** | Deposit/Withdraw history | `TransactionDao.insert(...)` |
| **Read** | Login, Balance, Mini Statement | `findByCardNumber`, `findPinHash`, `findBalance`, `findRecentByAccountId` |
| **Update** | Deposit/Withdraw balance | `AccountDao.updateBalance(...)` |
| **Update** | PIN Change | `AccountDao.updatePinHash(...)` |
| **Delete** | Close Account (cascade transactions) | `AccountDao.delete(...)` |

## 🔒 Security & Validation

- All SQL uses `PreparedStatement` with `?` parameters (no SQL injection).
- PINs hashed with BCrypt + random salt; never stored/displayed in plain text after creation.
- Balance updates and transaction history inserts are atomic (`setAutoCommit(false)` + `SELECT … FOR UPDATE` + commit/rollback).
- Money stored as `DECIMAL(12,2)`; positive amount validation; Rs. 10,000 withdrawal limit; insufficient balance check.
- Friendly inline errors and startup dialog instead of stack traces.
- Persistent **DEMO SIMULATION** watermark on the screen, header and receipts.

## 🪟 Rebuilding the `.exe`

The root `ATM.exe` is a single-file launcher embedding a jpackage app image. To rebuild it you need **JDK 21 for `jpackage`** (tested: **Eclipse Temurin JDK 21.0.13.1+2**; the JAR itself builds/runs on Oracle JDK 11.0.26) and Windows' built-in `.NET Framework 4.8 csc.exe` (tested 14.8.10001.0). Full fresh-install steps: **[SETUP_GUIDE.md](SETUP_GUIDE.md)** section 6.

```powershell
# 1. Build app JAR
mvn clean package

# 2. Build app image (input folder contains only the fat JAR)
New-Item -ItemType Directory -Force dist\input
Copy-Item target\atm-management-system.jar dist\input\
jpackage --type app-image --name ATM --app-version 1.1.0 --vendor "Dev Bank Demo" `
  --input dist\input --main-jar atm-management-system.jar --main-class prog.Main `
  --dest dist --icon packaging\atm.ico `
  --add-modules java.sql,java.naming,java.desktop,java.logging,java.management `
  --java-options "-Dfile.encoding=UTF-8"

# 3. Zip the app image and embed it into the single-file launcher
Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::CreateFromDirectory("dist\ATM", "dist\atm-app.zip")

& "C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe" `
  /nologo /target:winexe /optimize+ /win32icon:packaging\atm.ico `
  /r:System.dll /r:System.IO.Compression.dll /r:System.Windows.Forms.dll `
  /resource:dist\atm-app.zip,AtmApp.zip /out:ATM.exe packaging\AtmLauncher.cs
```

> `jpackage --type exe` can create a classic setup installer instead, but it requires **WiX Toolset 3.x** installed.

## 📚 Documentation

- **[SETUP_GUIDE.md](SETUP_GUIDE.md)** — fresh-machine installation guide with exact tool versions (JDK 11.0.26, Maven 3.9.10, MySQL 8.0.46, optional Temurin JDK 21 + `csc.exe`), step-by-step commands, verification checklist and troubleshooting.
- **[PROJECT_DOCUMENTATION.md](PROJECT_DOCUMENTATION.md)** — architecture, database design, class responsibilities, OOP/CRUD mapping, workflows, security, UI/animations, build/packaging, limitations & future scope.
- **[TEST_CASES.md](TEST_CASES.md)** — automated unit test results, integration smoke checks, 85 manual test cases and requirement traceability matrix.
- **[MYSQL_GUIDE.md](MYSQL_GUIDE.md)** — how to start/stop portable MySQL again, connect with GUI tools, restore ATM demo data, and practice SQL (with questions + solutions).

## 🩺 Troubleshooting

| Problem | Fix |
|---|---|
| `ATM Startup Error: Could not connect to MySQL...` | MySQL isn't running. Run `scripts\start-mysql.cmd`, verify with `Test-NetConnection 127.0.0.1 -Port 3306`, then open `ATM.exe` again. |
| `Access denied for user 'root'` | Password is not `root`. Check/remove `ATM_DB_PASSWORD` / `ATM_DB_USER` env vars or edit `db.properties`. |
| `ATM.exe` blocked by SmartScreen/policy | Choose **More info → Run anyway**, or run `java -jar target\atm-management-system.jar` instead. |
| PowerShell script blocked | Use the `.cmd` wrappers in `scripts\`, or run with `-ExecutionPolicy Bypass`. |
| Want a fresh demo account | In MySQL console (`scripts\mysql-cli.cmd`) run `DROP DATABASE bankmanagementsystem;` then restart the app — it recreates tables and demo data. |
| MySQL won't start | Check `C:\Users\Admin\mysql-portable\logs\mysqld.err.log`; another MySQL may be using port 3306. |

## 📜 License

This project is licensed under the MIT License.
