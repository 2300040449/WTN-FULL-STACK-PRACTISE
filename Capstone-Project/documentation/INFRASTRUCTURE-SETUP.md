# HMS Infrastructure Setup Guide (Windows)

## 1. MySQL 8.4 (Already Installed — Service Config Pending)
1. Open Start Menu → **MySQL 8.4 Configurator** (or run `"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql_configurator.exe"`).
2. Configure **Standalone MySQL Server** on port **`3306`** as Windows service `MySQL84`.
3. Set a strong `root` password (store it in your password manager — **never** commit it).
4. Initialize all 6 HMS schemas:
   ```powershell
   & "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p < database\schema\01-create-schemas.sql
   ```
5. Export env vars in PowerShell before running services:
   ```powershell
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "<your-mysql-password>"
   $env:JWT_SECRET = "<your-256-bit-random-secret>"
   ```

## 2. Docker Desktop & Apache Kafka (Optional / Required for Live Kafka)
1. Install **Docker Desktop for Windows** (WSL 2 backend is already available on this machine).
2. Start MySQL + Kafka together from `Capstone-Project/`:
   ```powershell
   docker compose up -d
   ```
3. Verify containers and ports:
   ```powershell
   .\scripts\health-check.ps1
   ```
