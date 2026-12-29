# Test & Verification Report

This report records **actual** executed build, test, and runtime verification results across `WTN-Fullstack-Practise`.

## Backend Modules

| Module | Build / Test Command | Result | Details |
| --- | --- | --- | --- |
| `Backend/Day-01-Spring-REST` | `.\mvnw.cmd test` | **PASS** | `25` tests run, `0` failures, `0` errors, `0` skipped (`StudentControllerTest`: 12, `StudentServiceTest`: 7, `StudentRepositoryTest`: 3, `StudentApiIntegrationTest`: 3) |
| `Backend/Day-01-Spring-REST` | Live HTTP on `http://localhost:8080` | **PASS** | `GET /students` (`200 []`), `GET /h2-console` (`200`), all CRUD + `400`/`404`/`409` verified with H2 SQL queries |
| `Backend/Day-02-Spring-Data-JPA` | `.\mvnw.cmd test` | **PASS** | `1` test run, `0` failures, `0` errors (`@DataJpaTest` on H2; live MySQL pending manual setup) |
| `Backend/Day-03-JPA-Advanced` | `.\mvnw.cmd test` | **PASS** | `1` test run, `0` failures, `0` errors (pagination, sorting, 1:1, 1:N, M:N, JPQL) |
| `Backend/Day-04-Exception-Handling` | `.\mvnw.cmd test` | **PASS** | `1` test run, `0` failures, `0` errors (`404`, `400` validation, `201`, `409` duplicate) |
| `Backend/Day-05-Spring-Testing` | `.\mvnw.cmd test` | **PASS** | `5` tests run, `0` failures, `0` errors (JUnit 5 + Mockito + MockMvc) |

## Frontend Modules (React, TypeScript, Angular)

*(Results will be recorded as each module is built and verified.)*

## Capstone Project (`Campus360`)

*(Results will be recorded as each stage is built and verified.)*
