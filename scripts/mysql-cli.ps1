$MySqlHome = "C:\Users\Admin\mysql-portable"
$mysql = Join-Path $MySqlHome "mysql\bin\mysql.exe"

function Test-MySqlPort {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $client.Connect("127.0.0.1", 3306)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

if (-not (Test-Path $mysql)) {
    Write-Host "ERROR: mysql client not found at $mysql"
    exit 1
}

if (-not (Test-MySqlPort)) {
    Write-Host "MySQL is not running. Start it first with scripts\start-mysql.cmd"
    exit 1
}

Write-Host "Connected to MySQL portable (database: bankmanagementsystem)."
Write-Host "Write SQL statements ending with ;   Type 'exit' or press Ctrl+C to quit."
Write-Host ""

$oldPassword = $env:MYSQL_PWD
$env:MYSQL_PWD = "root"
try {
    & $mysql --protocol=TCP -h 127.0.0.1 -P 3306 -u root --table --auto-rehash bankmanagementsystem
} finally {
    $env:MYSQL_PWD = $oldPassword
}
