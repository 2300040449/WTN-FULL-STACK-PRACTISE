# WTN Full Stack Practice

A structured practice repository for **Wipro Full Stack Development** assignments, built on Windows 11 with **Java 25**, **Spring Boot 4.2.1**, **Maven Wrapper**, and industry-standard backend, database, frontend, and testing workflows.

---

## Technology Stack

| Area | Stack / Tooling |
| --- | --- |
| **Backend (Java)** | Eclipse Temurin OpenJDK `25.0.5.1`, Spring Boot `4.2.1`, Spring WebMVC, Jakarta Validation, Maven Wrapper |
| **Testing & QA** | JUnit 5, Mockito (`@MockitoBean`), Spring MockMvc, Postman `12.42.3` |
| **Databases** | MySQL Community Server `8.4.9` + MySQL Workbench `26.10.0.1` *(manual configurator step pending)*; SQL Server 2025 Express also installed |
| **Frontend** | Node.js `v24.19.0` (Maintenance LTS), npm `11.17.0` (HTML5, CSS3, JavaScript, TypeScript, React — project-local tooling) |
| **Python** | Python `3.14.5`, pip `26.2.1`, `venv` |
| **Version Control** | Git `2.55.0.windows.5` |

---

## Repository Structure

```text
WTN-Fullstack-Practise/
├── Day-01-Spring-REST/          # Wipro Assignment 01 — Student Management REST API
│   ├── .mvn/wrapper/
│   ├── postman/
│   │   └── Student-Management-API.postman_collection.json
│   ├── screenshots/             # Add your actual Postman test screenshots here
│   ├── src/
│   ├── .gitignore
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── pom.xml
│   └── README.md
├── docs/
│   └── environment-setup.md     # Verified workstation setup & manual steps
├── scripts/
│   └── check-environment.ps1    # Read-only tool & environment audit script
├── .gitignore
└── README.md
```

Future assignment folders will be added only as new assignment requirements arrive.

---

## Quick Start

### 1. Check Your Development Environment

Run the read-only audit script from the repository root:

```powershell
.\scripts\check-environment.ps1
```

See [docs/environment-setup.md](docs/environment-setup.md) for installed versions, `JAVA_HOME`/`PATH` configuration, MySQL setup instructions, and SQL/Python/React quick references.

### 2. Run & Test Day 01 — Student Management REST API

```powershell
cd Day-01-Spring-REST

# Compile and execute JUnit 5 automated tests
.\mvnw.cmd clean test

# Start the API server on http://localhost:8080
.\mvnw.cmd spring-boot:run
```

### 3. Test Endpoints in Postman

1. Open **Postman**.
2. Click **Import** and choose `Day-01-Spring-REST/postman/Student-Management-API.postman_collection.json`.
3. With the server running at `http://localhost:8080`, test:
   - `POST /students`
   - `GET /students`
   - `GET /students/{id}`
   - `PUT /students/{id}`
   - `DELETE /students/{id}`

Full endpoint docs and JSON examples are in [Day-01-Spring-REST/README.md](Day-01-Spring-REST/README.md).

---

## Assignments Index

| Folder | Assignment | Status |
| --- | --- | --- |
| [Day-01-Spring-REST](Day-01-Spring-REST/) | Spring Boot Student Management REST API (CRUD, in-memory `ArrayList`, validation, exception handling, JUnit 5, Postman) | Built & verified (18 JUnit tests + 17 live HTTP checks passed) |

---

## Security & Git Hygiene

- Never commit passwords, API keys, `.env` files, or `application-local.properties`.
- Both root and project `.gitignore` files exclude `target/`, `node_modules/`, `.venv/`, IDE files, logs, and secret files.
- Always review `git status` and `git diff` before staging or pushing changes.

---

## Git & GitHub Workflow (When You Are Ready to Publish)

No Git repository has been initialized yet. When you are ready to publish:

```powershell
cd C:\Users\sujat\OneDrive\Music\Desktop\WTN-Fullstack-Practise

# 1. Initialize Git locally
git init -b main

# 2. Verify identity matches your GitHub account
git config --global user.name
git config --global user.email

# 3. Inspect files that will be tracked (confirm no secrets or target/ folders)
git status

# 4. Stage and commit
git add .
git commit -m "Add environment setup docs and Day 01 Spring Boot Student REST API"

# 5. Create an empty repository on GitHub (no README/gitignore), then link and push
git remote add origin https://github.com/<your-username>/<your-repo-name>.git
git push -u origin main
```
