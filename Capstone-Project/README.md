# Hospital Management System (HMS) — Wipro TalentNext Capstone

### Live Demo — Public Cloud Deployment (Azure HTTPS)
- **Live Website:** https://hms-wtn-2300040449.indiasouthcentral.cloudapp.azure.com
- **Hosting:** Microsoft Azure for Students (`Standard_B2ms`, 2 vCPUs, 8 GB RAM, Ubuntu 24.04 LTS, `indiasouthcentral`, Caddy automatic Let's Encrypt TLS).
- **Verified Cloud Status:** **12/12** Docker containers UP (`~3.3 GiB / 7.7 GiB` RAM used), **7/7** Eureka registrations `UP`, live HTTPS E2E checks passed (`200` `/login`, `401` missing JWT, `201` register, `200` login/`me`/`departments`/`notifications`, `403` cross-user access).
- **Cloud Guide:** [documentation/CLOUD-DEPLOYMENT.md](documentation/CLOUD-DEPLOYMENT.md)

## Architecture
`React + TypeScript Frontend (:5173)` → `Spring Cloud Gateway (:8080)` → `6 Microservices` → `MySQL 8.4 (6 isolated schemas)` + `Apache Kafka 3.9 (:9092)` + `Eureka (:8761)`

| Component | Port | Schema / Role | Verified Status |
| --- | --- | --- | --- |
| `eureka-server` | `8761` | Service Discovery | **UP** |
| `api-gateway` | `8080` | WebFlux Gateway + JWT filter + CORS | **UP** (Registered in Eureka) |
| `patient-service` | `8081` | `hospital_patient_db` | **UP** (Registered in Eureka) |
| `doctor-service` | `8082` | `hospital_doctor_db` | **UP** (Registered in Eureka) |
| `appointment-service` | `8083` | `hospital_appointment_db` | **UP** (Registered in Eureka) |
| `auth-service` | `8084` | `hospital_auth_db` | **UP** (Registered in Eureka) |
| `billing-service` | `8085` | `hospital_billing_db` | **UP** (Registered in Eureka) |
| `notification-service` | `8086` | `hospital_notification_db` | **UP** (Registered in Eureka) |
| MySQL `8.4.13` | `3306` | 6 isolated schemas | **UP** |
| Apache Kafka `3.9.0` | `9092` | `patient-events`, `appointment-events`, `billing-events` | **UP** |
| React Frontend (`vite v6.4.6`) | `5173` | Admin, Doctor, and Patient Portals | **UP** |

## Verified Results (2026-12-29)
- **Live Stack:** `11/11` components UP and `7/7` Spring Cloud services registered in Eureka as `UP`.
- **Backend Automated Tests:** `.\mvnw.cmd test` — `BUILD SUCCESS` across **9/9** Maven modules.
- **Frontend Tests & Build:** `npm test` — **5 passed, 0 failed** (`LoginPage.test.tsx`, `PortalRoutes.test.tsx`); `npm run build` — `tsc && vite build` (`2904 modules transformed`).
- **Live API Gateway & Distributed JWT Checks (`7/7 PASSED`):**
  - Missing JWT on `GET /api/patients` → `401 Unauthorized`
  - `POST /api/auth/register` (`PATIENT`) → `201 Created` (MySQL persistence)
  - `POST /api/auth/login` → `200 OK` (HS256 JWT)
  - `GET /api/auth/me` → `200 OK`
  - `GET /api/departments` (Gateway → `DOCTOR-SERVICE`) → `200 OK`
  - `GET /api/notifications/user/{own}` → `200 OK`
  - `GET /api/notifications/user/{other}` → `403 Forbidden`
- **Local Development Note:** Domain services currently use `spring.jpa.hibernate.ddl-auto=update` for local development convenience. This is **not** a production migration strategy (production deployments should use versioned Flyway/Liquibase migrations with `validate`).
- **Unverified / Environment Notes:** Automated Chrome DevTools browser screenshots were unavailable (`DevToolsActivePort` not enabled). Full end-to-end clinical workflow UI clicking through all portals remains manually testable against the live stack.

## Quick Start & Shutdown
```powershell
# 1. Configure local environment (never commit .env)
Copy-Item .env.example .env
# Edit .env with local DB_PASSWORD, MYSQL_ROOT_PASSWORD, and a strong JWT_SECRET

# 2. Start MySQL 8.4 and Apache Kafka
docker compose up -d

# 3. Start all 9 application services (Eureka, 6 microservices, API Gateway, React)
.\scripts\start-all.ps1

# 4. Check health
.\scripts\health-check.ps1

# 5. Stop tracked HMS processes
.\scripts\stop-all.ps1
```

## Documentation
- [TEST-REPORT.md](TEST-REPORT.md)
- [PROJECT-PROGRESS.md](PROJECT-PROGRESS.md)
- [CAPSTONE-REQUIREMENTS-TRACKER.md](documentation/CAPSTONE-REQUIREMENTS-TRACKER.md)
- [docker-compose.yml](docker-compose.yml)
- [.env.example](.env.example)

> **Disclaimer:** Educational prototype using synthetic data only — not a certified production healthcare system.
