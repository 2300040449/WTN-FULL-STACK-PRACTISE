# Day 09 — Netflix OSS & Spring Cloud (Eureka Service Discovery)

- **Eureka Dashboard:** `http://localhost:8761`
- **Registered Services:** `STUDENT-SERVICE` (`:8081`), `COURSE-SERVICE` (`:8082`), `MARKS-SERVICE` (`:8083`)
- **Service-to-Service Communication:** Spring Cloud LoadBalancer + OpenFeign (`@FeignClient(name = "course-service")`)

```mermaid
flowchart LR
    S["Student Service (:8081)"] -->|register & OpenFeign| E["Eureka Server (:8761)"]
    C["Course Service (:8082)"] -->|register| E
    M["Marks Service (:8083)"] -->|register| E
    S -->|HTTP via LoadBalancer| C
```
