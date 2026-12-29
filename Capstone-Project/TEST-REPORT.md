# Hospital Management System — Automated & Live Verification Report

**Verified Date:** 2026-12-29  
**Workspace:** `Capstone-Project`

## 1. Live Infrastructure & Service Health (`11/11 UP`)
- **MySQL 8.4.13 (`:3306`):** **UP** — 6 schemas initialized with Hibernate tables:
  - `hospital_appointment_db` (2 tables)
  - `hospital_auth_db` (1 table)
  - `hospital_billing_db` (1 table)
  - `hospital_doctor_db` (3 tables)
  - `hospital_notification_db` (1 table)
  - `hospital_patient_db` (1 table)
- **Apache Kafka 3.9.0 (`:9092`):** **UP** — topics `patient-events`, `appointment-events`, `billing-events` created and smoke-tested (`hms-kafka-ok`).
- **Eureka Server (`:8761`):** **UP** — 7/7 services registered as `UP`:
  - `API-GATEWAY`, `AUTH-SERVICE`, `PATIENT-SERVICE`, `DOCTOR-SERVICE`, `APPOINTMENT-SERVICE`, `BILLING-SERVICE`, `NOTIFICATION-SERVICE`
- **React Frontend (`:5173`):** **UP** (`VITE v6.4.6`)

## 2. Live API Gateway & Distributed JWT Security Verification (`7/7 PASSED`)
1. `GET http://localhost:8080/api/patients` (missing JWT) → **401 Unauthorized**
2. `POST http://localhost:8080/api/auth/register` (PATIENT) → **201 Created** (persisted in MySQL)
3. `POST http://localhost:8080/api/auth/login` → **200 OK** (HS256 JWT issued)
4. `GET http://localhost:8080/api/auth/me` (valid JWT) → **200 OK**
5. `GET http://localhost:8080/api/departments` (valid JWT) → **200 OK** (Gateway → `DOCTOR-SERVICE`)
6. `GET http://localhost:8080/api/notifications/user/2` (own JWT) → **200 OK** (Gateway → `NOTIFICATION-SERVICE`)
7. `GET http://localhost:8080/api/notifications/user/9999` (cross-user JWT) → **403 Forbidden**
8. Direct access to `:8086/api/notifications/user/1` without JWT → **401 Unauthorized**
9. `PATIENT` calling `:8084/api/auth/users` → **403 Forbidden**

## 3. Automated Test Suites & Build
- **Backend (`.\mvnw.cmd test`):** `BUILD SUCCESS` across **9/9** Maven modules (total time `01:24 min`).
- **Frontend (`npm test`):** **5 passed, 0 failed** (`LoginPage.test.tsx`: 2, `PortalRoutes.test.tsx`: 3).
- **Frontend (`npm run build`):** `tsc && vite build` (`2904 modules transformed`, built in `23.82s`).

## 4. Remaining Manual / Environment Note
- **Browser subagent:** Chrome remote debugging (`DevToolsActivePort`) is not enabled on this workstation, so automated browser screenshots could not be captured; live `/login`, Eureka, and `:8080` screenshots were previously captured manually by the user.
- **GitHub submission:** Ready (`.env`, `Capstone-Project/logs/`, and `Capstone-Project/.hms-pids.json` excluded by `.gitignore`). No commit or push performed.
