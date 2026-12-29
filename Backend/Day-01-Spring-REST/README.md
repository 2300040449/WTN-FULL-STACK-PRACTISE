# Day 01 — Student Management REST API (Spring Data JPA + H2)

## 1. Project Overview

A **Spring Boot Student Management REST API** built for **Wipro Assignment 01**, upgraded from in-memory `ArrayList` storage to an **H2 in-memory relational database** using **Spring Data JPA** and the **H2 Database Console**. It supports full **CRUD** operations (`Create`, `Read`, `Update`, `Delete`), Jakarta Bean Validation, case-insensitive duplicate-email prevention, centralized exception handling, automated JUnit 5/Mockito/JPA/integration tests, and a ready-to-import Postman collection.

---

## 2. Technology Stack

- **Java 25** (Eclipse Temurin OpenJDK `25.0.5.1`)
- **Spring Boot `4.2.1`**
  - `spring-boot-starter-webmvc` (REST API)
  - `spring-boot-starter-data-jpa` (Hibernate ORM + Spring Data JPA)
  - `spring-boot-starter-validation` (Jakarta Bean Validation)
  - `spring-boot-h2console` (Spring Boot 4 H2 Console module)
- **H2 Database `2.5.252`** (in-memory relational database)
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)
- **Testing:** JUnit 5, Mockito (`@MockitoExtension` / `@MockitoBean`), `@DataJpaTest`, `@WebMvcTest`, `@SpringBootTest`, Spring MockMvc
- **API Testing Tool:** Postman (`12.42.3`)

---

## 3. Project Architecture & Folder Structure

```text
Day-01-Spring-REST/
├── .mvn/wrapper/
│   └── maven-wrapper.properties
├── postman/
│   └── Student-Management-API.postman_collection.json
├── screenshots/
├── src/
│   ├── main/
│   │   ├── java/com/bhanu/studentmanagement/
│   │   │   ├── StudentManagementApplication.java
│   │   │   ├── controller/
│   │   │   │   └── StudentController.java
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateEmailException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── StudentNotFoundException.java
│   │   │   ├── model/
│   │   │   │   └── Student.java
│   │   │   ├── repository/
│   │   │   │   └── StudentRepository.java
│   │   │   └── service/
│   │   │       └── StudentService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/bhanu/studentmanagement/
│           ├── StudentApiIntegrationTest.java
│           ├── StudentControllerTest.java
│           ├── StudentRepositoryTest.java
│           └── StudentServiceTest.java
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

| Layer | Package | Responsibility |
| --- | --- | --- |
| **Model / Entity** | `com.bhanu.studentmanagement.model` | `Student` JPA entity mapped to `students` table with `IDENTITY` primary key, unique `email`, and validation annotations |
| **Repository** | `com.bhanu.studentmanagement.repository` | `StudentRepository extends JpaRepository<Student, Long>` with DB-level case-insensitive email existence checks |
| **Service** | `com.bhanu.studentmanagement.service` | Transactional business logic, input trimming, duplicate-email checks, not-found handling |
| **Controller** | `com.bhanu.studentmanagement.controller` | Maps HTTP endpoints and returns `ResponseEntity` with standard status codes |
| **Exception** | `com.bhanu.studentmanagement.exception` | Custom exceptions and `@RestControllerAdvice` for structured JSON error responses (including `DataIntegrityViolationException`) |

---

## 4. H2 Database & Configuration

This project uses an **H2 in-memory relational database** (`jdbc:h2:mem:studentdb`). Hibernate automatically creates the `STUDENTS` table when the application starts and drops it when the application stops.

> **Important:** Because the database is **in-memory**, all student records exist only while the application is running and **disappear when the application stops or restarts**. No external database server is required.

### `src/main/resources/application.properties`

```properties
# Application
spring.application.name=student-management
server.port=8080

# H2 Database Configuration
spring.datasource.url=jdbc:h2:mem:studentdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Accessing the H2 Console

1. Start the application with `.\mvnw.cmd spring-boot:run`.
2. Open your browser to: **`http://localhost:8080/h2-console`**
3. Enter these exact login details and click **Connect**:
   - **Driver Class:** `org.h2.Driver`
   - **JDBC URL:** `jdbc:h2:mem:studentdb`
   - **User Name:** `sa`
   - **Password:** *(leave blank)*

### Example SQL Queries to Inspect Records

```sql
SELECT * FROM STUDENTS;

SELECT COUNT(*) FROM STUDENTS;

SELECT * FROM STUDENTS
WHERE DEPARTMENT = 'ECE';
```

---

## 5. Prerequisites

- **JDK 25** installed with `JAVA_HOME` configured
- Internet access on the first build only (to download Maven dependencies)
- **Postman** (optional, for manual GUI API testing)

---

## 6. How to Run & Test

Open PowerShell inside `Day-01-Spring-REST`:

```powershell
# Run all automated tests (Controller, Service, Repository, Integration)
.\mvnw.cmd test

# Start the Spring Boot application on http://localhost:8080
.\mvnw.cmd spring-boot:run
```

On macOS / Linux / Git Bash:

```bash
./mvnw test
./mvnw spring-boot:run
```

> **Note on `clean` inside OneDrive:** Because this folder is synced by OneDrive, `.\mvnw.cmd clean test` may fail to delete `target\classes\com\bhanu\studentmanagement\controller` while OneDrive holds a file lock. Use `.\mvnw.cmd test`, or pause OneDrive syncing briefly before running `clean`.

---

## 7. Student Fields & Validation Rules

| JSON Field | DB Column | Type | Constraints |
| --- | --- | --- | --- |
| `studentId` | `student_id` | `Long` | Auto-generated primary key (`IDENTITY`) |
| `studentName` | `student_name` | `String` | Required, non-blank, max 100 characters |
| `department` | `department` | `String` | Required, non-blank, max 100 characters |
| `email` | `email` | `String` | Required, valid email, max 150 characters, unique (case-insensitive check + DB unique constraint) |
| `marks` | `marks` | `Double` | Required, between `0.0` and `100.0` inclusive |

---

## 8. API Endpoint Documentation & Sample JSON

Base URL: `http://localhost:8080`

| CRUD Action | Method | Endpoint | Success Status |
| --- | --- | --- | --- |
| Create | `POST` | `/students` | `201 Created` (`Location` header) |
| Read all | `GET` | `/students` | `200 OK` |
| Read one | `GET` | `/students/{id}` | `200 OK` |
| Update | `PUT` | `/students/{id}` | `200 OK` |
| Delete | `DELETE` | `/students/{id}` | `200 OK` |

### `POST /students`

Request:
```json
{
  "studentName": "Aarav Sharma",
  "department": "Computer Science",
  "email": "aarav.sharma@example.com",
  "marks": 88.5
}
```

Response (`201 Created`, header `Location: http://localhost:8080/students/1`):
```json
{
  "studentId": 1,
  "studentName": "Aarav Sharma",
  "department": "Computer Science",
  "email": "aarav.sharma@example.com",
  "marks": 88.5
}
```

### `GET /students`

Response (`200 OK`):
```json
[
  {
    "studentId": 1,
    "studentName": "Aarav Sharma",
    "department": "Computer Science",
    "email": "aarav.sharma@example.com",
    "marks": 88.5
  }
]
```

### `GET /students/{id}`

Response (`200 OK`):
```json
{
  "studentId": 1,
  "studentName": "Aarav Sharma",
  "department": "Computer Science",
  "email": "aarav.sharma@example.com",
  "marks": 88.5
}
```

### `PUT /students/{id}`

Request:
```json
{
  "studentName": "Aarav Sharma",
  "department": "ECE",
  "email": "aarav.sharma@example.com",
  "marks": 94.0
}
```

Response (`200 OK`):
```json
{
  "studentId": 1,
  "studentName": "Aarav Sharma",
  "department": "ECE",
  "email": "aarav.sharma@example.com",
  "marks": 94.0
}
```

### `DELETE /students/{id}`

Response (`200 OK`):
```json
{
  "message": "Student deleted successfully",
  "studentId": 1
}
```

---

## 9. HTTP Status Codes

| Status Code | Scenario | Example Message |
| --- | --- | --- |
| `200 OK` | Successful `GET`, `PUT`, or `DELETE` | Student object, list, or delete confirmation JSON |
| `201 Created` | Successful `POST /students` | Created student JSON + `Location` header |
| `400 Bad Request` | Validation error, non-numeric ID (`/students/abc`), or malformed JSON | `Validation failed for one or more fields` (with `fieldErrors`) |
| `404 Not Found` | Student ID does not exist | `Student not found with id: 999` |
| `409 Conflict` | Duplicate email (case-insensitive) or DB constraint violation | `A student with email 'AARAV.SHARMA@EXAMPLE.COM' already exists` |
| `500 Internal Server Error` | Unexpected server error | `An unexpected internal error occurred` |

---

## 10. Testing Instructions

### Automated Tests (`.\mvnw.cmd test`)

Latest verified run: **25 tests run, 0 failures, 0 errors, 0 skipped** (`BUILD SUCCESS`):
- `StudentControllerTest` (`@WebMvcTest`): `12` passed
- `StudentServiceTest` (JUnit 5 + Mockito): `7` passed
- `StudentRepositoryTest` (`@DataJpaTest` + H2): `3` passed
- `StudentApiIntegrationTest` (`@SpringBootTest` + MockMvc + H2): `3` passed

### Postman Collection

Import `postman/Student-Management-API.postman_collection.json` into Postman. It contains `8` requests:
1. Create Student (`POST /students` → `201 Created`)
2. Get All Students (`GET /students` → `200 OK`)
3. Get Student By ID (`GET /students/1` → `200 OK`)
4. Update Student (`PUT /students/1` → `200 OK`)
5. Delete Student (`DELETE /students/1` → `200 OK`)
6. Duplicate Email (`POST /students` → `409 Conflict`)
7. Invalid Student Data (`POST /students` → `400 Bad Request`)
8. Student Not Found (`GET /students/999` → `404 Not Found`)

---

## 11. Screenshot Checklist (`screenshots/`)

No screenshots are saved in `screenshots/` yet. After capturing genuine screenshots of your terminal, Postman, and H2 Console (e.g., with `Win + Shift + S`), save them under `screenshots/` and link them here using relative Markdown image paths:

- [ ] `01-application-startup.png` — Spring Boot startup on port `8080`
- [ ] `02-postman-create-student.png` — `POST /students` (`201 Created`)
- [ ] `03-postman-get-all-students.png` — `GET /students` (`200 OK`)
- [ ] `04-postman-get-student-by-id.png` — `GET /students/1` (`200 OK`)
- [ ] `05-postman-update-student.png` — `PUT /students/1` (`200 OK`)
- [ ] `06-postman-delete-student.png` — `DELETE /students/1` (`200 OK`)
- [ ] `07-postman-not-found.png` — `GET /students/999` (`404 Not Found`)
- [ ] `08-postman-duplicate-email.png` — Duplicate email (`409 Conflict`)
- [ ] `09-postman-validation-error.png` — Validation error (`400 Bad Request`)
- [ ] `10-test-results.png` — `.\mvnw.cmd test` summary (`25` passed)
