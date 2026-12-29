# Day 02 — Spring Data JPA and Database Connectivity

## Exercises Covered
1. **Exercise 1:** Connect Spring Boot with MySQL (`studentdb`), configure `application.properties` via environment variables, create `Student` entity & `StudentRepository` (`save()`, `findAll()`, `findById()`, `deleteById()`).
2. **Exercise 2:** Custom repository finder methods: `findByDepartment()`, `findByStudentName()`, `findByMarksGreaterThan()`.
3. **Exercise 3:** Verify records in MySQL using `database/schema.sql`.

## Database Setup (MySQL)
1. Start MySQL 8.4 (complete **MySQL 8.4 Configurator** if not done yet).
2. Run `database/schema.sql` in MySQL Workbench or CLI.
3. Set environment variables (never hardcode passwords):
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/studentdb"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
```

## Run & Test
```powershell
.\mvnw.cmd test             # Uses H2 in-memory test profile
.\mvnw.cmd spring-boot:run  # Connects to MySQL using env vars
```

## Endpoints
- `POST /students`
- `GET /students`
- `GET /students/{id}`
- `DELETE /students/{id}`
- `GET /students/department/{department}`
- `GET /students/search?name=Priya%20Nair`
- `GET /students/marks-greater-than/80`

## Status
- Automated tests (`@DataJpaTest` on H2): verify with `.\mvnw.cmd test`.
- Live MySQL verification: **BLOCKED** until MySQL 8.4 Configurator service & root password are set up manually.
