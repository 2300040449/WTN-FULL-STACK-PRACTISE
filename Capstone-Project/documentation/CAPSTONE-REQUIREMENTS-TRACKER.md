# HMS Capstone Requirements Tracker

Maps every Wipro TalentNext Capstone exercise to its **Hospital Management System (HMS)** equivalent.

| Original Wipro Capstone Item | HMS Equivalent | Implementation Location | Status | Notes |
| --- | --- | --- | --- | --- |
| Student Registration Service | Patient Registration Service (`:8081`) | `backend/patient-service/` | **IN PROGRESS** | Full CRUD, search, pagination, Kafka events |
| Course Management Service | Doctor & Department Service (`:8082`) | `backend/doctor-service/` | **IN PROGRESS** | Doctors, departments, availability slots |
| Marks Management Service | Appointment & Visit Records Service (`:8083`) | `backend/appointment-service/` | **IN PROGRESS** | Booking, conflict prevention, visit notes |
| Auth / Role Security | Auth Service (`:8084`, JWT + `ADMIN`/`DOCTOR`/`PATIENT`) | `backend/auth-service/` | **IN PROGRESS** | BCrypt, JWT, RBAC |
| Billing Extension | Billing Service (`:8085`) | `backend/billing-service/` | **IN PROGRESS** | `BigDecimal` invoices, duplicate prevention |
| Notification Extension | Notification Service (`:8086`) | `backend/notification-service/` | **IN PROGRESS** | Kafka consumers, in-app notifications |
| Eureka Discovery Server | Eureka Server (`:8761`) | `backend/eureka-server/` | **IN PROGRESS** | Registers all 6 microservices |
| Spring Cloud Gateway | API Gateway (`:8080`) | `backend/api-gateway/` | **IN PROGRESS** | Discovery routing, CORS, correlation IDs |
| React / Angular Frontend | React + TypeScript + Vite + Tailwind HMS (`:5173`) | `frontend/` | **IN PROGRESS** | Role-specific Admin/Doctor/Patient dashboards |
| MySQL Schemas | 6 separate schemas (`hospital_*_db`) | `database/schema/` | **IMPLEMENTED** | SQL init scripts created; live MySQL pending manual config |
| Kafka Event Bus | `patient-events`, `appointment-events`, `billing-events` | `docker-compose.yml` | **BLOCKED** | Docker/Kafka not installed locally |
| Resilience4J Circuit Breaker | Appointment → Doctor fallback | `backend/appointment-service/` | **IN PROGRESS** | `CLOSED`/`OPEN`/`HALF_OPEN` config |
| Postman Collection | HMS Collection + Local Env | `postman/` | **NOT STARTED** | Planned in Phase 8 |
| GenAI Report & Docs | Architecture, DB, Security, API, Demo | `documentation/` | **IN PROGRESS** | Tracker & Env Setup created |
