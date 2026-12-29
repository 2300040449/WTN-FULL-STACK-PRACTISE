# Day 03 — Spring Data JPA Advanced Operations

## Exercises Covered
1. **Pagination & Sorting:** Page-by-page student retrieval, sorting by `studentName` and `marks`, department-based filtering.
2. **Entity Relationships:**
   - `Student` ↔ `Address` (**One-to-One**)
   - `Department` ↔ `Student` (**One-to-Many / Many-to-One**)
   - `Student` ↔ `Course` (**Many-to-Many** via `student_courses` join table)
   - `@JsonIgnore` prevents circular JSON serialization.
3. **Custom JPQL Queries:** `findTopScorers(minMarks)` and `findAverageMarksByDepartment(deptName)`.

## Run & Test
```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```
