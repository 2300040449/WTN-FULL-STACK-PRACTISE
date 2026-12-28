# Development Environment Setup

This document records the actual verified state of the Windows Full Stack Development workstation used for `WTN-Fullstack-Practise`.

---

## 1. Machine & OS

| Property | Verified Value |
| --- | --- |
| Operating System | Microsoft Windows 11 Home (64-bit, Build `26300`) |
| CPU | Intel(R) Core(TM) 7 150U (10 cores / 12 logical processors) |
| RAM | `15.69 GB` |
| Virtualization | `HypervisorPresent=True`, `WSLService` running (WSL 2 default distro: `Ubuntu-22.04`) |
| Disk Free (`C:`) | `123.28 GB` free / `458.52 GB` total *(after installations)* |

---

## 2. Installed Software & Verified Versions

| Software | Version | Source | Location / Notes |
| --- | --- | --- | --- |
| **Eclipse Temurin OpenJDK** | `25.0.5.1+2-LTS` (`javac 25.0.5.1`) | Pre-installed (Eclipse Adoptium) | `C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot` |
| **Git** | `2.55.0.windows.5` | Pre-installed | `C:\Program Files\Git\cmd\git.exe` |
| **Node.js** | `v24.19.0` (Maintenance LTS) | Pre-installed | `C:\Program Files\nodejs\node.exe` |
| **npm** | `11.17.0` | Pre-installed (with Node.js) | `C:\Program Files\nodejs\npm.cmd` |
| **Python** | `3.14.5` | Pre-installed | `C:\Users\sujat\AppData\Local\Python\pythoncore-3.14-64\python.exe` |
| **pip** | `26.2.1` | Pre-installed (with Python) | `C:\Users\sujat\AppData\Local\Python\bin\pip.exe` |
| **winget** | `v1.30.320` | Pre-installed (Microsoft) | Windows Package Manager |
| **MySQL Community Server** | `8.4.9` | Installed via `winget` (`Oracle.MySQL`) | `C:\Program Files\MySQL\MySQL Server 8.4\` *(manual configurator step pending — see Section 5)* |
| **MySQL Workbench** | `26.10.0.1` (`26.10.1` in registry) | Installed via `winget` (`Oracle.MySQLWorkbench`) | `C:\Users\sujat\AppData\Local\Programs\MySQL\` |
| **Postman** | `12.42.3` | Installed via `winget` (`Postman.Postman`) | `C:\Users\sujat\AppData\Local\Postman\Postman.exe` |
| **SQL Server 2025 Express** | `17.0` (`MSSQL$SQLEXPRESS` running) | Pre-installed (left untouched) | `C:\Program Files\Microsoft SQL Server` (with SSMS `22.8.2`) |
| **VS Code / Antigravity** | VS Code `1.148.0`, Antigravity `2.9.1` / IDE `2.10.0` | Pre-installed | Editor / IDE |

### Optional / Future Tools (Not Installed)

- **Global Maven:** Not required — each Java project includes Maven Wrapper (`mvnw` / `mvnw.cmd`).
- **PostgreSQL 17:** Optional secondary relational database (`winget install --id PostgreSQL.PostgreSQL.17`).
- **Docker Desktop:** Optional; hardware supports it, but deferred to save RAM/disk.
- **MongoDB / Redis:** Optional future extensions.

---

## 3. Environment Variables & Configuration Applied

1. **`JAVA_HOME` (User scope):**
   ```text
   C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot
   ```
   Used by Maven Wrapper (`mvnw.cmd`) and Java/Spring tooling.

2. **User `PATH` reordering (Python fix):**
   Moved `C:\Users\sujat\AppData\Local\Python\bin` **ahead** of `C:\Users\sujat\AppData\Local\Microsoft\WindowsApps` so typing `python` launches Python `3.14.5` instead of the Microsoft Store stub.

3. **npm global folder:**
   Created `C:\Users\sujat\AppData\Roaming\npm` so `npm list -g` succeeds without `ENOENT`.

4. **PowerShell Execution Policy:**
   Set `CurrentUser` scope to `RemoteSigned` so `npm` and local scripts such as `scripts/check-environment.ps1` run smoothly.

5. **Git identity (already configured, preserved):**
   - `user.name`: `Bhanu Teja Bheemavaram`
   - `user.email`: `2300040449@kluniversity.in`

> **Tip:** Close and reopen any existing terminal or IDE window so it picks up the updated `JAVA_HOME` and `PATH`.

---

## 4. Verification Commands

Run the read-only environment audit script anytime from the repository root:

```powershell
.\scripts\check-environment.ps1
```

Or verify individual tools manually:

```powershell
echo $env:JAVA_HOME
java -version
javac -version
git --version
node -v
npm -v
python --version
pip --version
python -m venv --help
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" --version
```

---

## 5. Manual Setup Steps Still Required

### A. Complete MySQL Server 8.4 Configuration

MySQL Server binaries (`mysql.exe`, `mysqld.exe`) are installed, but the database service and root password must be configured interactively so your password is never handled by scripts or stored in files:

1. Open Start Menu → **MySQL 8.4 Configurator** (or run `"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql_configurator.exe"`).
2. Choose **Standalone MySQL Server**, default port **`3306`**.
3. Set a strong **root** password (store it in your password manager — **never** commit it to Git or `application.properties`).
4. Keep **Configure MySQL Server as a Windows Service** checked (e.g., `MySQL84`, auto-start optional).
5. Finish configuration and verify the service is running:
   ```powershell
   Get-Service MySQL*
   ```
6. *(Optional)* Add `C:\Program Files\MySQL\MySQL Server 8.4\bin` to your User `PATH` so you can run `mysql` from any terminal.
7. Open **MySQL Workbench** from the Start Menu and connect to `127.0.0.1:3306` with user `root` and your chosen password.

### B. Beginner SQL Quick Reference (Once MySQL Is Running)

```sql
-- Create and select a local practice database
CREATE DATABASE student_practice;
USE student_practice;

-- Create a table
CREATE TABLE students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    marks DECIMAL(5,2) NOT NULL CHECK (marks BETWEEN 0 AND 100)
);

-- Insert a record
INSERT INTO students (student_name, department, email, marks)
VALUES ('Aarav Sharma', 'Computer Science', 'aarav.sharma@example.com', 88.50);

-- Read records
SELECT * FROM students;

-- Update a record
UPDATE students
SET department = 'AI and Data Science', marks = 94.00
WHERE student_id = 1;

-- Delete a record
DELETE FROM students
WHERE student_id = 1;
```

### C. Python Virtual Environment Quick Reference (For Future Projects)

Always isolate Python packages inside a project-local virtual environment:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
# Install project packages only when needed, e.g.:
# pip install fastapi uvicorn
```

### D. Frontend / React Quick Reference (For Future Projects)

Keep dependencies project-local rather than installing global npm packages:

```powershell
# Example using Vite when starting a future React assignment
npm create vite@latest my-react-app -- --template react-ts
cd my-react-app
npm install
npm run dev
```

### E. Spring Boot + Java 25 Stack Reference

- **Selected Spring Boot version:** `4.2.1` (Spring Framework 7, native Java 25 support)
- **Modular starters used in Day 01:** `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-validation-test`
- **Future database / security starters (add only when required):** `spring-boot-starter-data-jpa`, `mysql-connector-j`, `spring-boot-starter-security`
- **Secrets rule:** When connecting Spring Boot to MySQL later, pass credentials via environment variables (e.g., `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) instead of hardcoding passwords in `application.properties`.
