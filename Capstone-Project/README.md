# Campus360 — Student and Academic Management Portal (Capstone Project)

## Architecture Overview

```mermaid
flowchart LR
    UI["React Frontend (:5173)"] --> GW["API Gateway (:8080)"]
    GW --> EU["Eureka Server (:8761)"]
    GW --> AUTH["Auth Service (:8084) — JWT + RBAC"]
    GW --> STU["Student Service (:8081)"]
    GW --> CRS["Course Service (:8082)"]
    GW --> MRK["Marks Service (:8083)"]
    STU -->|student-events| K["Apache Kafka (:9092)"]
    K --> MRK
    STU --> DB[("MySQL 8.4 (:3306)")]
    CRS --> DB
    MRK --> DB
```

## Roles & Access Control
- **Admin:** Manage students, courses, authorized user accounts, and reports.
- **Faculty:** View permitted students, manage marks for authorized courses, view academic performance.
- **Student:** View own profile, courses, and marks.

## Structure
- `frontend/` — React dashboard
- `auth-service/` (`:8084`) — JWT authentication & RBAC
- `student-service/` (`:8081`) — Student CRUD & Kafka producer
- `course-service/` (`:8082`) — Course management
- `marks-service/` (`:8083`) — Marks management & Kafka consumer
- `api-gateway/` (`:8080`) — Spring Cloud Gateway
- `eureka-server/` (`:8761`) — Service discovery
- `database/`, `postman/`, `documentation/`, `screenshots/`, `scripts/`
