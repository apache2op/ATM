# 🐬 Portable MySQL Guide (for ATM + SQL practice)

This project uses a **portable MySQL 8.0.46** server installed at:

```text
C:\Users\Admin\mysql-portable
```

It runs as a normal background program (no Windows service, no admin rights needed). Your data is saved on disk, so it survives restarts.

## Connection details

| Setting | Value |
|---|---|
| Host | `127.0.0.1` |
| Port | `3306` |
| User | `root` |
| Password | `root` |
| ATM database | `bankmanagementsystem` |
| Tables used by ATM | `accounts`, `transactions` |

Important folders/files:

```text
C:\Users\Admin\mysql-portable\
├── mysql\bin\mysql.exe        # SQL command-line client
├── mysql\bin\mysqld.exe       # MySQL server
├── mysql\bin\mysqladmin.exe   # shutdown/admin commands
├── my.ini                     # configuration (port, data folder, logs)
├── data\                      # ALL databases are stored here
└── logs\mysqld.err.log        # server log (check here if startup fails)
```

> After restarting your PC, MySQL will not be running automatically. Start it with the script below before running the ATM or practising SQL.

## 🆕 Fresh PC? Install portable MySQL 8.0.46 from scratch

If `C:\Users\Admin\mysql-portable` does not exist yet (new computer), see **[SETUP_GUIDE.md](SETUP_GUIDE.md) section 4** for full copy-paste steps. Quick version from the project folder:

```powershell
$mysqlHome = "C:\Users\Admin\mysql-portable"
New-Item -ItemType Directory -Force -Path $mysqlHome | Out-Null
curl.exe -L --fail -o "$env:TEMP\mysql-8.0.46-winx64.zip" "https://cdn.mysql.com/Downloads/MySQL-8.0/mysql-8.0.46-winx64.zip"
Expand-Archive "$env:TEMP\mysql-8.0.46-winx64.zip" -DestinationPath $mysqlHome -Force
Rename-Item "$mysqlHome\mysql-8.0.46-winx64" "mysql"
New-Item -ItemType Directory -Force -Path "$mysqlHome\data","$mysqlHome\logs" | Out-Null
Copy-Item ".\scripts\my.ini.template" "$mysqlHome\my.ini"

# Initialize once (empty root password for localhost)
& "$mysqlHome\mysql\bin\mysqld.exe" --defaults-file="$mysqlHome\my.ini" --initialize-insecure --console

# Start using project helper script
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-mysql.ps1

# Set root password = root (run once)
& "$mysqlHome\mysql\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root --skip-password -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root'; CREATE USER IF NOT EXISTS 'root'@'127.0.0.1' IDENTIFIED WITH mysql_native_password BY 'root'; GRANT ALL PRIVILEGES ON *.* TO 'root'@'127.0.0.1' WITH GRANT OPTION; FLUSH PRIVILEGES;"
```

> The helper scripts assume the folder `C:\Users\Admin\mysql-portable`. If you use a different path, update paths in `my.ini` (from `scripts\my.ini.template`) and `$MySqlHome` in `scripts\start-mysql.ps1`, `stop-mysql.ps1`, `mysql-cli.ps1`.

## ▶️ Start MySQL

From the project folder (`D:\git\ATM`):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-mysql.ps1
```

**Or simply double-click:** `scripts\start-mysql.cmd`

Expected output:

```text
Starting portable MySQL...
MySQL is running.
  Host: 127.0.0.1   Port: 3306   User: root   Password: root
```

Running it again when MySQL is already running is safe — it just says `MySQL is already running`.

## 🧑‍💻 Open the SQL practice console

With MySQL running:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\mysql-cli.ps1
```

**Or double-click:** `scripts\mysql-cli.cmd`

You will see the `mysql>` prompt connected to `bankmanagementsystem`. Type SQL statements ending with `;` and press Enter.

```sql
SHOW TABLES;
SELECT account_id, full_name, city, balance FROM accounts;
```

Type `exit` (or press `Ctrl+C`) to leave the console.

## ⏹️ Stop MySQL

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\stop-mysql.ps1
```

**Or double-click:** `scripts\stop-mysql.cmd`

## 🔍 Check if MySQL is running

```powershell
Test-NetConnection 127.0.0.1 -Port 3306
```

`TcpTestSucceeded : True` means it is running. You can also check `Get-Process mysqld`.

## ▶️ Run the ATM app

1. Start MySQL (script above).
2. Run `dist\ATM\ATM.exe` (keep the whole `dist\ATM` folder together), or:
   ```powershell
   java -jar target\atm-management-system.jar
   ```
3. Login with demo account:
   - **Card Number:** `5040936000000001`
   - **PIN:** `1234`
   - **Balance:** Rs. 5,000

If `bankmanagementsystem` does not exist yet, the app creates it, creates the tables and adds the demo account automatically.

## 🖥️ Connect with a GUI tool (optional)

If you later install MySQL Workbench, HeidiSQL, DBeaver, etc., use:

- Connection type: TCP/IP
- Hostname: `127.0.0.1`
- Port: `3306`
- Username: `root`
- Password: `root`
- Database/Schema: `bankmanagementsystem` (or `sql_practice` after you create it below)

## 🛠️ Manual commands (if you don't want to use the scripts)

Start server (this keeps the terminal busy; use a second terminal for the client):

```powershell
& "C:\Users\Admin\mysql-portable\mysql\bin\mysqld.exe" --defaults-file="C:\Users\Admin\mysql-portable\my.ini"
```

Open the SQL client:

```powershell
& "C:\Users\Admin\mysql-portable\mysql\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root -proot bankmanagementsystem
```

Shut down the server:

```powershell
& "C:\Users\Admin\mysql-portable\mysql\bin\mysqladmin.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root -proot shutdown
```

---

# 📚 SQL Practice

## 1. Explore the ATM database

```sql
SHOW DATABASES;
USE bankmanagementsystem;
SHOW TABLES;
DESCRIBE accounts;
DESCRIBE transactions;
```

Table summary:

- **`accounts`** — one row per customer account. Important columns:
  `account_id` (PK), `full_name`, `city`, `state`, `account_type`, `card_number` (unique), `pin_hash` (BCrypt hash, never plain text), `balance` (DECIMAL), `created_at`.
- **`transactions`** — one row per deposit/withdrawal:
  `transaction_id` (PK), `account_id` (FK → `accounts.account_id`), `transaction_date`, `type` (`DEPOSIT` / `WITHDRAWAL`), `amount`, `balance_after`.

> ⚠️ Use `SELECT` freely on `bankmanagementsystem`. Be careful with `UPDATE` / `DELETE` there — it changes the live ATM demo data. For free-form practice with writes, create a separate `sql_practice` database (below).

## 2. Practice database (safe to modify)

Copy-paste this into the MySQL console:

```sql
CREATE DATABASE IF NOT EXISTS sql_practice;
USE sql_practice;

DROP TABLE IF EXISTS students;
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(60) NOT NULL,
    city       VARCHAR(40),
    marks      INT
);

INSERT INTO students (name, city, marks) VALUES
('Aarav',  'Pune',   82),
('Diya',   'Mumbai', 91),
('Kabir',  'Pune',   67),
('Meera',  'Delhi',  75),
('Rohan',  'Mumbai', 58),
('Sneha',  'Pune',   88);
```

This gives you a small table you can freely `INSERT`, `UPDATE`, `DELETE` and query.

## 3. Practice questions (ATM database — read-only)

Try these yourself first, then check the sample solutions.

1. Show the name, city, account type and balance of all accounts.
2. Show only accounts from Maharashtra, sorted by balance (highest first).
3. Count how many accounts exist.
4. Find the total of all balances in the bank.
5. Show the average balance for each account type.
6. Show the latest 5 transactions (newest first).
7. Show all deposits greater than Rs. 1,000.
8. Show each customer's name together with their transactions (type, amount, date).
9. For each account, calculate total deposited and total withdrawn.
10. Find accounts that have no transactions yet.
11. Calculate each account's balance from its transactions and compare with `accounts.balance`.

### Sample solutions

```sql
USE bankmanagementsystem;

-- 1
SELECT full_name, city, account_type, balance FROM accounts;

-- 2
SELECT full_name, balance
FROM accounts
WHERE state = 'Maharashtra'
ORDER BY balance DESC;

-- 3
SELECT COUNT(*) AS total_accounts FROM accounts;

-- 4
SELECT SUM(balance) AS total_bank_balance FROM accounts;

-- 5
SELECT account_type, AVG(balance) AS average_balance
FROM accounts
GROUP BY account_type;

-- 6
SELECT transaction_id, account_id, type, amount, transaction_date
FROM transactions
ORDER BY transaction_id DESC
LIMIT 5;

-- 7
SELECT * FROM transactions
WHERE type = 'DEPOSIT' AND amount > 1000;

-- 8
SELECT a.full_name, t.type, t.amount, t.transaction_date
FROM accounts a
JOIN transactions t ON a.account_id = t.account_id
ORDER BY t.transaction_id DESC;

-- 9
SELECT a.full_name,
       SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE 0 END) AS total_deposited,
       SUM(CASE WHEN t.type = 'WITHDRAWAL' THEN t.amount ELSE 0 END) AS total_withdrawn
FROM accounts a
LEFT JOIN transactions t ON a.account_id = t.account_id
GROUP BY a.account_id, a.full_name;

-- 10
SELECT a.full_name
FROM accounts a
LEFT JOIN transactions t ON a.account_id = t.account_id
WHERE t.transaction_id IS NULL;

-- 11
SELECT a.account_id, a.full_name, a.balance AS stored_balance,
       COALESCE(SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE -t.amount END), 0) AS calculated_balance
FROM accounts a
LEFT JOIN transactions t ON a.account_id = t.account_id
GROUP BY a.account_id, a.full_name, a.balance;
```

## 4. Practice questions (CRUD using `sql_practice`)

```sql
USE sql_practice;

-- CREATE
INSERT INTO students (name, city, marks) VALUES ('Isha', 'Delhi', 79);

-- READ
SELECT * FROM students ORDER BY marks DESC;
SELECT city, COUNT(*) AS student_count, AVG(marks) AS avg_marks
FROM students
GROUP BY city;
SELECT name, marks FROM students
WHERE marks > (SELECT AVG(marks) FROM students);

-- UPDATE
UPDATE students SET marks = marks + 5 WHERE city = 'Pune';

-- DELETE
DELETE FROM students WHERE marks < 60;

-- Top 2 students
SELECT name, marks FROM students ORDER BY marks DESC LIMIT 2;
```

## 5. Reset the ATM demo database

If you experiment too much in `bankmanagementsystem`, you can reset it. In the MySQL console (or any DB selected):

```sql
DROP DATABASE bankmanagementsystem;
```

Then start the ATM app again — it automatically recreates the database, tables and demo account (`5040936000000001` / PIN `1234` / Rs. 5,000).

## 6. Backup (optional)

To export the ATM database to a file:

```powershell
$env:MYSQL_PWD = "root"
& "C:\Users\Admin\mysql-portable\mysql\bin\mysqldump.exe" --protocol=TCP -h 127.0.0.1 -P 3306 -u root --databases bankmanagementsystem --result-file="D:\git\ATM\atm_backup.sql"
Remove-Item Env:MYSQL_PWD
```

## 7. Note about `mvn test`

Running `mvn test` in the project creates a temporary database `bankmanagementsystem_test` for the JUnit integration tests and drops it automatically when the suite finishes. Your `bankmanagementsystem` data and `sql_practice` data are never touched. If MySQL is not running, the integration tests are skipped with a message telling you to start it.

## 8. Troubleshooting

| Problem | Fix |
|---|---|
| ATM shows `Could not connect to MySQL` | MySQL is not running. Run `scripts\start-mysql.cmd`, wait for `MySQL is running`, then start ATM. |
| Script asks/prompts or PowerShell says execution policy | Use the `.cmd` files in `scripts\`, or run `powershell -ExecutionPolicy Bypass -File .\scripts\...ps1`. |
| `Access denied for user 'root'` | Use password `root`. Also check no `ATM_DB_*` environment variables are overriding it: `Get-ChildItem Env:ATM_*`. |
| `Can't connect to MySQL server` in the console | Port 3306 is closed — run the start script first. |
| MySQL won't start | Open `C:\Users\Admin\mysql-portable\logs\mysqld.err.log` and read the last lines. Another MySQL already using port 3306 is a common cause. |
| Data looks weird after practice | Drop `bankmanagementsystem` and restart the ATM app (see section 5). |

All databases and practice data live in `C:\Users\Admin\mysql-portable\data`. Copy that folder if you want to back everything up before experimenting.
