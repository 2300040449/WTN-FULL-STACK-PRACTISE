# Day 01 — Student Management REST API

## Assignment Objective

Build a **Spring Boot Student Management REST API** using **Java 25**, **Maven Wrapper**, and **Spring WebMVC** supporting full **CRUD** operations (`Create`, `Read`, `Update`, `Delete`) with in-memory `ArrayList` storage, input validation, duplicate-email prevention, centralized exception handling, JUnit 5 tests, and a Postman collection.

---

## REST Architecture & Concepts

A **REST (Representational State Transfer)** API exposes resources over HTTP using standard verbs and JSON payloads:

| Layer | Package | Responsibility |
| --- | --- | --- |
| **Model** | `com.bhanu.studentmanagement.model` | Defines the `Student` data structure and Bean Validation rules (`@NotBlank`, `@Email`, `@DecimalMin`, `@DecimalMax`). |
| **Controller** | `com.bhanu.studentmanagement.controller` | Maps HTTP endpoints (`GET`, `POST`, `PUT`, `DELETE`) to service calls and returns appropriate status codes. |
| **Service** | `com.bhanu.studentmanagement.service` | Holds business logic, generates unique IDs, enforces unique emails, and manages the in-memory `ArrayList`. |
| **Exception** | `com.bhanu.studentmanagement.exception` | Custom exceptions (`StudentNotFoundException`, `DuplicateEmailException`) and `@RestControllerAdvice` for consistent JSON error responses. |

### HTTP Methods & CRUD Mapping

| CRUD Action | HTTP Method | Endpoint | Success Status |
| --- | --- | --- | --- |
| Read all | `GET` | `/students` | `200 OK` |
| Read one | `GET` | `/students/{id}` | `200 OK` |
| Create | `POST` | `/students` | `201 Created` (+ `Location` header) |
| Update | `PUT` | `/students/{id}` | `200 OK` |
| Delete | `DELETE` | `/students/{id}` | `200 OK` |

---

## Project Structure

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
│   │   │   └── service/
│   │   │       └── StudentService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/bhanu/studentmanagement/
│           ├── StudentControllerTest.java
│           └── StudentServiceTest.java
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## Student Fields & Validation Rules

| Field | Type | Validation |
| --- | --- | --- |
| `studentId` | `Long` | Auto-generated sequentially starting at `1` |
| `studentName` | `String` | Required, non-blank, max 100 characters |
| `department` | `String` | Required, non-blank, max 100 characters |
| `email` | `String` | Required, valid email format, max 150 characters, unique (case-insensitive) |
| `marks` | `Double` | Required, between `0.0` and `100.0` inclusive |

---

## API Endpoints & JSON Examples

Base URL: `http://localhost:8080`

### 1. Create Student — `POST /students`

Request body:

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

### 2. Get All Students — `GET /students`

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

### 3. Get Student by ID — `GET /students/{id}`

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

### 4. Update Student — `PUT /students/{id}`

Request body:

```json
{
  "studentName": "Aarav Sharma",
  "department": "AI and Data Science",
  "email": "aarav.sharma@example.com",
  "marks": 94.0
}
```

Response (`200 OK`):

```json
{
  "studentId": 1,
  "studentName": "Aarav Sharma",
  "department": "AI and Data Science",
  "email": "aarav.sharma@example.com",
  "marks": 94.0
}
```

### 5. Delete Student — `DELETE /students/{id}`

Response (`200 OK`):

```json
{
  "message": "Student deleted successfully",
  "studentId": 1
}
```

### Error Responses

| Scenario | Status | Example Response |
| --- | --- | --- |
| Missing student ID | `404 Not Found` | `{ "status": 404, "error": "Not Found", "message": "Student not found with id: 99", "path": "/students/99" }` |
| Duplicate email | `409 Conflict` | `{ "status": 409, "error": "Conflict", "message": "A student with email 'aarav.sharma@example.com' already exists", "path": "/students" }` |
| Validation error | `400 Bad Request` | `{ "status": 400, "error": "Bad Request", "message": "Validation failed for one or more fields", "fieldErrors": { "marks": "Marks must not exceed 100" } }` |
| Invalid ID type (`/students/abc`) | `400 Bad Request` | `{ "status": 400, "error": "Bad Request", "message": "Invalid value 'abc' for parameter 'id'", "path": "/students/abc" }` |
| Malformed JSON | `400 Bad Request` | `{ "status": 400, "error": "Bad Request", "message": "Malformed JSON request body or invalid field type", "path": "/students" }` |

---

## How to Build, Test, and Run

Open PowerShell inside `Day-01-Spring-REST`:

```powershell
# Compile and run JUnit 5 automated tests
.\mvnw.cmd clean test

# Start the Spring Boot application on port 8080
.\mvnw.cmd spring-boot:run
```

On macOS/Linux/Git Bash:

```bash
./mvnw clean test
./mvnw spring-boot:run
```

---

## Testing with Postman

1. Open **Postman**.
2. Click **Import** → select `postman/Student-Management-API.postman_collection.json`.
3. Ensure the Spring Boot server is running at `http://localhost:8080`.
4. Run the requests in order:
   1. **Create Student (`POST /students`)** — creates student `1`
   2. **Get All Students (`GET /students`)**
   3. **Get Student By ID (`GET /students/1`)**
   4. **Update Student (`PUT /students/1`)**
   5. **Delete Student (`DELETE /students/1`)**
5. Save your actual test screenshots inside the `screenshots/` folder.

---

## Limitations of In-Memory Storage

- **No persistence:** All student records live inside an `ArrayList` in RAM. Restarting the application clears all data and resets the ID counter to `1`.
- **Single-instance only:** Data cannot be shared across multiple running server instances.
- **No pagination or querying:** Suitable for small learning exercises; production systems use a relational database (such as MySQL or PostgreSQL) via Spring Data JPA.

