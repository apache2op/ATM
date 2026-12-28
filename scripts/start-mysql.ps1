$MySqlHome = "C:\Users\Admin\mysql-portable"
$mysqld = Join-Path $MySqlHome "mysql\bin\mysqld.exe"
$config = Join-Path $MySqlHome "my.ini"
$logDir = Join-Path $MySqlHome "logs"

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

if (-not (Test-Path $mysqld)) {
    Write-Host "ERROR: MySQL not found at $mysqld"
    exit 1
}

New-Item -ItemType Directory -Force -Path $logDir | Out-Null

if (Test-MySqlPort) {
    Write-Host "MySQL is already running on 127.0.0.1:3306."
    Write-Host "  User: root   Password: root   Port: 3306"
    exit 0
}

Write-Host "Starting portable MySQL..."
Start-Process -FilePath $mysqld -ArgumentList "--defaults-file=$config" -WorkingDirectory $MySqlHome -WindowStyle Hidden

$ready = $false
for ($i = 0; $i -lt 40; $i++) {
    Start-Sleep -Milliseconds 500
    if (Test-MySqlPort) {
        $ready = $true
        break
    }
}

if ($ready) {
    Write-Host "MySQL is running."
    Write-Host "  Host: 127.0.0.1   Port: 3306   User: root   Password: root"
    Write-Host "  Data folder: $MySqlHome\data"
    Write-Host "  Log file:    $logDir\mysqld.err.log"
    exit 0
} else {
    Write-Host "ERROR: MySQL did not start. Check $logDir\mysqld.err.log"
    exit 1
}
