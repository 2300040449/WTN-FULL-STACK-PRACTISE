# Environment Setup & Compatibility Decisions

## 1. Detected Workstation Environment

| Tool / Component | Detected Version | Status | Notes |
| --- | --- | --- | --- |
| **OS** | Microsoft Windows 11 Home (64-bit, Build `26300`) | Installed | PowerShell 5.1 |
| **Java (JDK)** | Eclipse Temurin OpenJDK `25.0.5.1+2-LTS` (`javac 25.0.5.1`) | Installed | `JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot` |
| **Git** | `2.55.0.windows.5` | Installed | Repo root: `WTN-Fullstack-Practise` (branch: `master`) |
| **Node.js** | `v24.19.0` (Maintenance LTS) | Installed | `C:\Program Files\nodejs\node.exe` |
| **npm** | `11.17.0` | Installed | `C:\Program Files\nodejs\npm.cmd` |
| **Python / pip** | `Python 3.14.5` / `pip 26.2.1` | Installed | Used for utility scripts |
| **MySQL Server** | `8.4.9` (`Oracle.MySQL`) | Installed (Manual config pending) | Binaries at `C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe`; Windows service not yet initialized |
| **MySQL Workbench** | `26.10.0.1` (`Oracle.MySQLWorkbench`) | Installed | GUI client ready once MySQL service is configured |
| **Postman** | `12.42.3` (`Postman.Postman`) | Installed | Desktop API client |
| **TypeScript (`tsc`)** | Not installed globally | Project-local | Installed locally inside `Day-24-TypeScript/` via `npm install --save-dev typescript` |
| **Angular CLI (`ng`)** | Not installed globally | Project-local / npx | Used locally per Angular project |
| **Docker / Compose** | Not installed | Optional / Blocked for live broker | Deferred — Docker Desktop requires user installation approval |
| **Apache Kafka** | Not installed | Optional / Blocked for live broker | Automated tests use mocks / unit tests; `docker-compose.yml` provided for live broker |

## 2. Version Compatibility Decisions

| Layer | Selected Version | Reason |
| --- | --- | --- |
| **Day 01 Spring Boot** | `4.2.1` (Java `25`) | Already working and verified (`25/25` tests passing) with H2 `2.5.252` and `spring-boot-h2console`. Preserved untouched. |
| **Spring Cloud / Microservices (Days 08–13 & Capstone)** | `spring-boot-starter-parent` compatible with Spring Cloud | Each microservice uses Maven Wrapper and H2 for automated tests; MySQL configuration uses environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). |
| **React (Days 14–22 & Capstone)** | React + Vite | `HANDS-ON LAB EXERCISES - Copy.docx` explicitly permits Vite because Create React App (CRA) is deprecated. |
| **TypeScript (Day 24)** | TypeScript (project-local `devDependency`) | Compiles with `npx tsc` without modifying global system packages. |
| **Angular (Days 25–33)** | Angular (project-local CLI) | Standalone components + modern `@if` / `@for` / `@switch` control flow, plus documented legacy `*ngIf` / `*ngFor` / `*ngSwitch` equivalents. |

## 3. Port Allocation Plan

| Service / App | Port | Status |
| --- | --- | --- |
| Day 01 Spring REST / Capstone API Gateway | `8080` | Currently used by running Day 01 server (PID `48488`) |
| Student Service | `8081` | Reserved |
| Course Service | `8082` | Reserved |
| Marks Service | `8083` | Reserved |
| Auth Service (Capstone) | `8084` | Reserved |
| Eureka Discovery Server | `8761` | Reserved |
| MySQL Server | `3306` | Pending manual MySQL 8.4 Configurator |
| Apache Kafka Broker | `9092` | Pending Docker/Kafka setup |
| React (Vite) | `5173` | Reserved |
| Angular (`ng serve`) | `4200` | Reserved |
