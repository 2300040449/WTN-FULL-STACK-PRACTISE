# Day 13 — GenAI and Backend Evaluation Lab Report

## Exercise 1: REST API Test Cases Generated & Verified
- Valid creation (`POST /students` → `201 Created` + `Location` header)
- Case-insensitive duplicate email (`POST /students` → `409 Conflict`)
- Validation errors: blank name/department, invalid email, marks `< 0` or `> 100` (`400 Bad Request` with `fieldErrors`)
- Nonexistent ID (`GET /students/999` → `404 Not Found`)
- Invalid ID type (`GET /students/abc` → `400 Bad Request`)
- Malformed JSON (`400 Bad Request`)

*(All executed and verified in `Day-01-Spring-REST`.)*

## Exercise 2: Spring Boot Exception Explanation & Debugging
**Exception observed during Day 01:** `Port 8080 was already in use` (`ApplicationContextException`).
- **Root cause:** An earlier Spring Boot instance was still listening on port `8080`.
- **Debug steps (PowerShell):** `Get-NetTCPConnection -LocalPort 8080 -State Listen` → inspect PID with `Get-CimInstance Win32_Process` → stop the old process or run with `--server.port=8081`.

## Exercise 3: Verified SQL Queries (H2 Console)
```sql
SELECT * FROM STUDENTS;
SELECT COUNT(*) FROM STUDENTS;
SELECT * FROM STUDENTS WHERE DEPARTMENT = 'ECE';
```

## Exercise 4: Spring Boot Service Code Review Improvements
- Replaced `ArrayList` in `Day-01` with `StudentRepository` (`Spring Data JPA`) and `@Transactional` methods.
- Added DB-level `unique = true` constraint on `email` plus `DataIntegrityViolationException` → `409 Conflict`.
- Added case-insensitive `existsByEmailIgnoreCase` and `existsByEmailIgnoreCaseAndStudentIdNot` repository queries.

## Exercise 5: Backend Mini-Project Architecture
Combines `Student`, `Course`, and `Marks` services with **Eureka** (`:8761`), **API Gateway** (`:8080`), **Resilience4J**, **Kafka** (`student-events`), **MySQL**, **Swagger UI**, and **JUnit/Mockito**.
