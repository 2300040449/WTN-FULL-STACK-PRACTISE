# Hospital Management System (HMS) — Final Completion Audit

Audit Date: `2026-12-29`
Workspace: `C:\Users\sujat\OneDrive\Music\Desktop\WTN-Fullstack-Practise\Capstone-Project`

Status Legend:
- **AUTOMATED TEST VERIFIED** — implemented and verified via automated Maven/JUnit or Vite build
- **IMPLEMENTED** — source/config exists, awaiting live runtime or expanded tests
- **PARTIALLY IMPLEMENTED** — core implementation exists; secondary pages/endpoints or deeper checks remain
- **BLOCKED** — requires external infrastructure not installed/configured on this Windows machine

---

## 1. Backend Microservices Inventory (`Java 25`, `Spring Boot 4.2.1`, `Spring Cloud 2026.0.0`)

| Service | Port | Schema | Status | Automated Test Evidence |
| --- | --- | --- | --- | --- |
| `eureka-server` | `8761` | — | **IMPLEMENTED** | `@EnableEurekaServer`; live startup pending |
| `api-gateway` | `8080` | — | **AUTOMATED TEST VERIFIED** | `JwtGatewayFilterTest`: `1/1` passed (HS256, `exp`, `iss`, header sanitization) |
| `auth-service` | `8084` | `hospital_auth_db` | **AUTOMATED TEST VERIFIED** | `AuthServiceTest`: `2/2` passed (BCrypt, HS256 JWT, `PATIENT`-only registration) |
| `patient-service` | `8081` | `hospital_patient_db` | **AUTOMATED TEST VERIFIED** | `PatientServiceTest`: `2/2`, `PatientEventProducerTest`: `1/1` passed |
| `doctor-service` | `8082` | `hospital_doctor_db` | **AUTOMATED TEST VERIFIED** | `DoctorServiceTest`: `2/2` passed |
| `appointment-service` | `8083` | `hospital_appointment_db` | **AUTOMATED TEST VERIFIED** | `AppointmentServiceTest`: `3/3`, `DoctorAvailabilityClientTest`: `1/1` (Resilience4J `CLOSED` → `OPEN` → `HALF_OPEN` → `CLOSED`) |
| `billing-service` | `8085` | `hospital_billing_db` | **AUTOMATED TEST VERIFIED** | `BillingServiceTest`: `2/2` passed (OpenFeign `COMPLETED` check, `BigDecimal`, duplicate guard) |
| `notification-service` | `8086` | `hospital_notification_db` | **AUTOMATED TEST VERIFIED** | `NotificationServiceTest`: `1/1`, `HmsEventConsumerTest`: `1/1` passed |

---

## 2. Key Architecture & Feature Audit

| Requirement | Status | Evidence / Remaining Gap |
| --- | --- | --- |
| OpenFeign (Appointment → Patient & Doctor) | **AUTOMATED TEST VERIFIED** | `PatientFeignClient`, `DoctorFeignClient` invoked in `AppointmentService.book()` |
| OpenFeign (Billing → Appointment & Doctor) | **AUTOMATED TEST VERIFIED** | `AppointmentFeignClient`, `DoctorFeignClient` invoked in `BillingService.generate()` |
| Resilience4J Circuit Breaker (Appointment → Doctor) | **AUTOMATED TEST VERIFIED** | Programmatic `CircuitBreaker` in `DoctorAvailabilityClient` (no AOP self-invocation bypass); `HTTP 503` on outage, `HTTP 409` on doctor unavailable |
| Kafka Producers & Consumers (`patient-events`, `appointment-events`, `billing-events`) | **IMPLEMENTED / PARTIAL** | `PatientEventProducer`, `AppointmentEventProducer`, `BillingEventProducer`, `AppointmentEventConsumer`, `HmsEventConsumer` implemented; live broker **BLOCKED** (Docker/Kafka not installed) |
| Distributed JWT Security | **PARTIALLY IMPLEMENTED** | `auth-service` (`JwtService`, BCrypt, `SecurityConfig`) + `api-gateway` (`JwtGatewayFilter`) verified; per-service resource-server filters not yet replicated into all 5 domain services |
| React + TypeScript Frontend (`frontend/`) | **PARTIALLY IMPLEMENTED** | `LoginPage`, `RegisterPage`, `AuthContext`, `ProtectedRoute`, `/admin/*`, `/doctor/*`, `/patient/*` portal shells compile & build cleanly (`vite v6.4.6`, `0` vulnerabilities); individual sub-page tables/charts/forms remain to be expanded |
| MySQL 8.4 (6 isolated schemas) | **BLOCKED (live)** | `database/schema/01-create-schemas.sql` + `docker-compose.yml` ready; manual **MySQL 8.4 Configurator** setup required |
| Apache Kafka Broker | **BLOCKED (live)** | `docker-compose.yml` (`apache/kafka:3.9.0`) ready; **Docker Desktop** not installed |
| Postman Collection | **IMPLEMENTED** | `postman/Hospital-Management.postman_collection.json` + `Local.postman_environment.json` |
| Screenshots | **NOT IMPLEMENTED** | Pending live infrastructure startup for genuine screenshots |
