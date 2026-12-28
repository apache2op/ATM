$MySqlHome = "C:\Users\Admin\mysql-portable"
$mysqladmin = Join-Path $MySqlHome "mysql\bin\mysqladmin.exe"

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

if (-not (Test-MySqlPort)) {
    Write-Host "MySQL is not running."
    exit 0
}

$oldPassword = $env:MYSQL_PWD
$env:MYSQL_PWD = "root"
try {
    & $mysqladmin --protocol=TCP -h 127.0.0.1 -P 3306 -u root shutdown 2>$null
} finally {
    $env:MYSQL_PWD = $oldPassword
}

for ($i = 0; $i -lt 20; $i++) {
    Start-Sleep -Milliseconds 250
    if (-not (Test-MySqlPort)) {
        Write-Host "MySQL stopped."
        exit 0
    }
}
Write-Host "MySQL did not stop. You can close it from Task Manager (mysqld.exe)."
exit 1
