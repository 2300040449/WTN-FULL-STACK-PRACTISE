# Day 10 — Spring Cloud Gateway

Discovery-based routing through `http://localhost:8080`:
- `/api/students/**` → `lb://STUDENT-SERVICE` (`/students/**`)
- `/api/courses/**` → `lb://COURSE-SERVICE` (`/courses/**`)
- `/api/marks/**` → `lb://MARKS-SERVICE` (`/marks/**`)

Gateway centralizes routing, cross-cutting CORS, rate limiting, and JWT validation so clients never need to know internal service ports (`8081`–`8083`).
