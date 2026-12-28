# 🛠️ Fresh Machine Setup Guide — ATM Management System

Step-by-step instructions to install everything needed on a fresh Windows machine and run this project locally.

## Exact versions used (tested)

| Tool | Exact version used | Required? | Purpose |
|---|---|---|---|
| OS | Windows 11 x64 (build 10.0.26300) | — | Tested platform (Windows 10/11 x64 should work) |
| Java (JDK) | **Oracle JDK 11.0.26** (`java 11.0.26+7-LTS`, `javac 11.0.26`) | Yes (to build / run the JAR) | Compile, run tests, run `java -jar` |
| Maven | **Apache Maven 3.9.10** | Yes (to build) | Build, dependency download, run tests |
| MySQL Server (portable) | **MySQL Community Server 8.0.46** (`mysql-8.0.46-winx64.zip`) | Yes | Database `bankmanagementsystem` (port `3306`, `root` / `root`) |
| JDBC Driver | `com.mysql:mysql-connector-j:8.0.33` | Auto (Maven) | MySQL connection from Java |
| JCalendar | `com.toedter:jcalendar:1.4` | Auto (Maven) | Date picker on signup |
| jBCrypt | `org.mindrot:jbcrypt:0.4` | Auto (Maven) | PIN hashing |
| JUnit 5 | `org.junit.jupiter:junit-jupiter:5.10.2` | Auto (Maven, test scope) | Automated tests |
| Git | Git for Windows **2.56.1** (`2.56.1.windows.1`) | Optional | Clone / push (ZIP download also works) |
| PowerShell | Windows PowerShell 5.1 (built into Windows) | Yes | Helper scripts |
| JDK 21 (for rebuilding EXE only) | **Eclipse Temurin JDK 21.0.13.1+2** (`jpackage 21.0.13.1`) | Optional | Build the self-contained `ATM.exe` app image |
| .NET Framework 4.8 `csc.exe` | **14.8.10001.0** (built into Windows) | Optional | Compile single-file launcher `packaging/AtmLauncher.cs` |

> **Pre-built `ATM.exe` note:** The repository already includes `ATM.exe` with a bundled Java 21 runtime inside. If you only want to **run** the app using `ATM.exe`, you do **not** need to install Java or Maven — only **MySQL 8.0.46** is required. Install JDK 11 + Maven when you want to build/test/run from source (`java -jar`, `mvn test`, `mvn clean package`).

---

## 1. Get the project

Option A — clone with Git (Git for Windows **2.56.1** optional; download from https://git-scm.com/download/win):

```powershell
git clone https://github.com/apache2op/ATM.git D:\git\ATM
cd D:\git\ATM
```

Option B — download ZIP: open https://github.com/apache2op/ATM, click **Code → Download ZIP**, extract it, and open PowerShell in the extracted folder (for example `D:\git\ATM`).

All commands below assume PowerShell is open in the project folder (`D:\git\ATM`).

---

## 2. Install Java (Oracle JDK 11.0.26)

1. Download **JDK 11.0.26 Windows x64 installer** from the Oracle JDK 11 archive:
   - https://www.oracle.com/java/technologies/javase/jdk11-archive-downloads.html
   - File: `jdk-11.0.26_windows-x64_bin.exe` (or `.msi`)
   - *(Oracle login may be required; any JDK 11.0.x works, but 11.0.26 is what was tested.)*
2. Run the installer with default options (installs to `C:\Program Files\Java\jdk-11`).
3. In PowerShell, set `JAVA_HOME` and add Java to `PATH` (for current + future sessions):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-11"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
[Environment]::SetEnvironmentVariable("JAVA_HOME", $env:JAVA_HOME, "User")
[Environment]::SetEnvironmentVariable("Path", "$env:JAVA_HOME\bin;" + [Environment]::GetEnvironmentVariable("Path", "User"), "User")
```

4. Verify (open a new PowerShell if needed):

```powershell
java -version
# Expected:
# java version "11.0.26" 2025-01-21 LTS
# Java(TM) SE Runtime Environment 18.9 (build 11.0.26+7-LTS-187)

javac -version
# Expected: javac 11.0.26
```

---

## 3. Install Maven (Apache Maven 3.9.10)

1. Download the binary ZIP:
   - https://archive.apache.org/dist/maven/maven-3/3.9.10/binaries/apache-maven-3.9.10-bin.zip
2. Extract it to `C:\tools\apache-maven-3.9.10` (so `bin\mvn.cmd` exists inside).
3. Add Maven to `PATH` in PowerShell:

```powershell
$env:MAVEN_HOME = "C:\tools\apache-maven-3.9.10"
$env:Path = "$env:MAVEN_HOME\bin;$env:Path"
[Environment]::SetEnvironmentVariable("MAVEN_HOME", $env:MAVEN_HOME, "User")
[Environment]::SetEnvironmentVariable("Path", "$env:MAVEN_HOME\bin;" + [Environment]::GetEnvironmentVariable("Path", "User"), "User")
```

4. Verify:

```powershell
mvn -v
# Expected:
# Apache Maven 3.9.10 ...
# Maven home: ...\apache-maven-3.9.10
# Java version: 11.0.26, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-11
```

---

## 4. Install Portable MySQL 8.0.46 (no admin / no Windows service needed)

This installs MySQL as a normal user program in `C:\Users\Admin\mysql-portable`, listening on `127.0.0.1:3306` with user `root` and password `root`.

### 4.1 Download and extract

Option A — use the direct ZIP URL in PowerShell (about 248 MB):

```powershell
$mysqlHome = "C:\Users\Admin\mysql-portable"
New-Item -ItemType Directory -Force -Path $mysqlHome | Out-Null
curl.exe -L --fail -o "$env:TEMP\mysql-8.0.46-winx64.zip" "https://cdn.mysql.com/Downloads/MySQL-8.0/mysql-8.0.46-winx64.zip"
Expand-Archive "$env:TEMP\mysql-8.0.46-winx64.zip" -DestinationPath $mysqlHome -Force
Rename-Item "$mysqlHome\mysql-8.0.46-winx64" "mysql"
New-Item -ItemType Directory -Force -Path "$mysqlHome\data","$mysqlHome\logs" | Out-Null
```

Option B — manual download: open https://dev.mysql.com/downloads/mysql/8.0.html, choose **MySQL Community Server 8.0.46 → Windows (x86, 64-bit), ZIP Archive**, extract it to `C:\Users\Admin\mysql-portable`, and rename the extracted folder `mysql-8.0.46-winx64` to `mysql`.

Expected folder layout:

```text
C:\Users\Admin\mysql-portable\
├── mysql\        (bin\mysqld.exe, bin\mysql.exe, ...)
├── data\         (empty before initialization)
├── logs\         (empty before first start)
└── my.ini
```

### 4.2 Create `my.ini`

Copy the template included in the project:

```powershell
Copy-Item ".\scripts\my.ini.template" "$mysqlHome\my.ini"
```

*(If you chose a different folder than `C:\Users\Admin\mysql-portable`, edit `basedir`, `datadir`, `log-error` and `pid-file` in `my.ini`, and update `$MySqlHome` in the three files inside `scripts\`.)*

Template content (`scripts/my.ini.template`):

```ini
[mysqld]
basedir=C:/Users/Admin/mysql-portable/mysql
datadir=C:/Users/Admin/mysql-portable/data
port=3306
bind-address=127.0.0.1
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
default_authentication_plugin=mysql_native_password
disable_log_bin
max_connections=50
log-error=C:/Users/Admin/mysql-portable/logs/mysqld.err.log
pid-file=C:/Users/Admin/mysql-portable/logs/mysqld.pid

[client]
host=127.0.0.1
port=3306
default-character-set=utf8mb4
```

### 4.3 Initialize the data directory (first time only)

```powershell
& "$mysqlHome\mysql\bin\mysqld.exe" --defaults-file="$mysqlHome\my.ini" --initialize-insecure --console
```

Wait until it exits without errors. This creates the `data\` files and `root@localhost` with an empty password. (Warnings about `default_authentication_plugin` / `mysql_native_password` being deprecated are harmless in MySQL 8.0.)

### 4.4 Start MySQL

From the project folder (`D:\git\ATM`):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-mysql.ps1
```

**Or double-click:** `scripts\start-mysql.cmd`

Expected output:

```text
Starting portable MySQL...
MySQL is running.
  Host: 127.0.0.1   Port: 3306   User: root   Password: root
```

### 4.5 Set the root password to `root` (first time only)

The app expects `root` / `root` by default. With MySQL running:

```powershell
& "$mysqlHome\mysql\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root --skip-password -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root'; CREATE USER IF NOT EXISTS 'root'@'127.0.0.1' IDENTIFIED WITH mysql_native_password BY 'root'; GRANT ALL PRIVILEGES ON *.* TO 'root'@'127.0.0.1' WITH GRANT OPTION; FLUSH PRIVILEGES;"
```

### 4.6 Verify MySQL

```powershell
& "$mysqlHome\mysql\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root -proot -e "SELECT VERSION();"
```

Expected output:

```text
+-----------+
| VERSION() |
+-----------+
| 8.0.46    |
+-----------+
```

Useful daily commands (also see `MYSQL_GUIDE.md`):

| Action | Command |
|---|---|
| Start MySQL | `scripts\start-mysql.cmd` (or `start-mysql.ps1`) |
| Open SQL console | `scripts\mysql-cli.cmd` (or `mysql-cli.ps1`) |
| Stop MySQL | `scripts\stop-mysql.cmd` (or `stop-mysql.ps1`) |
| Check port | `Test-NetConnection 127.0.0.1 -Port 3306` |

> MySQL is portable and not a Windows service — after a PC restart, run `scripts\start-mysql.cmd` again. All databases persist in `C:\Users\Admin\mysql-portable\data`.

---

## 5. Build, test and run the project

Make sure you are in the project folder (`D:\git\ATM`) and MySQL is running (`scripts\start-mysql.cmd`).

### 5.1 Build + run all automated tests

```powershell
mvn clean package
```

What happens:
- Maven downloads dependencies (`mysql-connector-j 8.0.33`, `jcalendar 1.4`, `jbcrypt 0.4`, `junit-jupiter 5.10.2`).
- Compiles Java 11 sources.
- Runs **37 tests** — 20 unit tests + 17 MySQL integration tests (uses a temporary `bankmanagementsystem_test` database that is created and dropped automatically; demo data is never touched).
- Expected: `Tests run: 37, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.
- Produces the runnable fat JAR: `target\atm-management-system.jar`.

> If MySQL is not running, the 17 integration tests are **skipped** with a message (the build still succeeds). Start MySQL to run everything.

Run tests only: `mvn test`.

### 5.2 Run the app

**Option A — prebuilt single-file EXE (no Java needed):**

Double-click **`D:\git\ATM\ATM.exe`** (or run `.\ATM.exe`).

- Contains app + bundled Java runtime; first run extracts to `%LOCALAPPDATA%\DevBankATM\1.1.0`, later runs are instant.
- Opens the ATM kiosk maximized; native title bar has minimize / maximize-restore / close; resize with mouse edges/corners.
- If SmartScreen warns (unsigned exe): **More info → Run anyway**.

**Option B — run with Oracle JDK 11.0.26 from the built JAR:**

```powershell
java -jar target\atm-management-system.jar
```

Silent mode (no sound effects):

```powershell
java -DATM_SOUND=false -jar target\atm-management-system.jar
```

### 5.3 Login and verify the database

Demo credentials:

| Field | Value |
|---|---|
| Card Number | `5040936000000001` |
| PIN | `1234` |
| Starting Balance | Rs. 5,000 |

On first launch the app automatically creates the `bankmanagementsystem` database, `accounts` and `transactions` tables, and the demo account. Optional manual check:

```powershell
& "C:\Users\Admin\mysql-portable\mysql\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root -proot -e "SHOW TABLES FROM bankmanagementsystem; SELECT account_id, full_name, card_number, balance FROM bankmanagementsystem.accounts;"
```

### 5.4 Stop MySQL when done (optional)

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\stop-mysql.ps1
```

---

## 6. Optional — rebuild `ATM.exe` from source

To rebuild the single-file Windows executable you need **JDK 21** (`jpackage` is not available in JDK 11), the built JAR, and Windows' built-in C# compiler.

1. Install **Eclipse Temurin JDK 21.0.13.1+2** (Windows x64 `.msi`) from https://adoptium.net/temurin/releases/?version=21 (the build we used came from the Adoptium API: `jdk-21.0.13.1+2`).
2. From the project folder (with MySQL running so tests pass):

```powershell
$jpackage = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.1+2\bin\jpackage.exe"
# Adjust the path to wherever Temurin JDK 21 was installed.

mvn clean package

New-Item -ItemType Directory -Force dist\input | Out-Null
Copy-Item target\atm-management-system.jar dist\input\atm-management-system.jar -Force

if (Test-Path dist\ATM) { Remove-Item -Recurse -Force dist\ATM }
& $jpackage --type app-image --name ATM --app-version 1.1.0 --vendor "Dev Bank Demo" `
  --input dist\input --main-jar atm-management-system.jar --main-class prog.Main `
  --dest dist --icon packaging\atm.ico `
  --add-modules java.sql,java.naming,java.desktop,java.logging,java.management `
  --java-options "-Dfile.encoding=UTF-8"

Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = "dist\atm-app.zip"
if (Test-Path $zip) { Remove-Item $zip -Force }
[System.IO.Compression.ZipFile]::CreateFromDirectory("dist\ATM", $zip, [System.IO.Compression.CompressionLevel]::Optimal, $false)

if (Test-Path ATM.exe) { Remove-Item ATM.exe -Force }
& "C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe" `
  /nologo /target:winexe /optimize+ /win32icon:packaging\atm.ico `
  /r:System.dll /r:System.IO.Compression.dll /r:System.Windows.Forms.dll `
  "/resource:$zip,AtmApp.zip" /out:ATM.exe packaging\AtmLauncher.cs
```

Result: new single-file `ATM.exe` in the project root. Clean up staging files if you like: `Remove-Item -Recurse -Force dist`.

---

## 7. Quick verification checklist

Run these one by one in a new PowerShell after setup:

```powershell
java -version                        # 11.0.26
mvn -v                               # Apache Maven 3.9.10, Java 11.0.26
cd D:\git\ATM
.\scripts\start-mysql.cmd            # starts MySQL 8.0.46 on 127.0.0.1:3306
mvn clean package                    # 37 tests pass, BUILD SUCCESS
.\ATM.exe                            # opens ATM kiosk maximized
```

Then login with `5040936000000001` / `1234`.

---

## 8. Other useful tools (optional)

| Tool | Why | Link |
|---|---|---|
| MySQL Workbench / HeidiSQL / DBeaver | GUI SQL client for practice (use host `127.0.0.1`, port `3306`, user `root`, password `root`) | https://www.mysql.com/products/workbench/ / https://www.heidisql.com/ / https://dbeaver.io/ |
| IntelliJ IDEA / Eclipse | Open the folder as a Maven project and run `prog.Main` | https://www.jetbrains.com/idea/ / https://eclipseide.org/ |
| Git for Windows 2.56.1 | Clone / push changes | https://git-scm.com/download/win |

## 9. Troubleshooting

| Problem | Cause / Fix |
|---|---|
| `'java' is not recognized` | `JAVA_HOME`/`PATH` not set in **new** PowerShell; redo section 2 and open new terminal |
| `'mvn' is not recognized` | Add Maven `bin` to PATH (section 3) and reopen terminal; verify `mvn -v` shows Java 11.0.26 |
| `mvn` runs with wrong Java | Ensure `JAVA_HOME=C:\Program Files\Java\jdk-11`; Maven prints the Java version in `mvn -v` |
| `ATM Startup Error: Could not connect to MySQL` | MySQL not started or wrong password. Run `scripts\start-mysql.cmd`, verify `Test-NetConnection 127.0.0.1 -Port 3306`, check `my.ini` paths/log `C:\Users\Admin\mysql-portable\logs\mysqld.err.log` |
| `Access denied for user 'root'` | Set password per section 4.5; ensure no old `ATM_DB_USER` / `ATM_DB_PASSWORD` env vars override it |
| `Port 3306 already in use` | Another MySQL is running; stop it or change port in `my.ini` **and** set `ATM_DB_URL=jdbc:mysql://127.0.0.1:<port>/bankmanagementsystem?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| MySQL won't start after extraction | Check `my.ini` paths match your folder; run initialize step 4.3 once; read `logs\mysqld.err.log` |
| Integration tests skipped | MySQL not running — start it, then `mvn test` |
| `jpackage` not recognized | Only in JDK 17+; install JDK 21 (section 6) for rebuilding EXE; running from JAR only needs JDK 11 |
| `ATM.exe` blocked by SmartScreen/App Control | Unsigned executable — choose "More info → Run anyway" or run the JAR instead |

More details: [`README.md`](README.md) · [`MYSQL_GUIDE.md`](MYSQL_GUIDE.md) · [`TEST_CASES.md`](TEST_CASES.md) · [`PROJECT_DOCUMENTATION.md`](PROJECT_DOCUMENTATION.md)
