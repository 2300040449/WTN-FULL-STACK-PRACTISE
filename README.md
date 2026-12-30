<div align="center">

# Hospital Management System

### Cloud-Deployed Full Stack Healthcare Management Platform

A full-stack healthcare management application built with **Spring Boot microservices**, **React**, **TypeScript**, **MySQL 8.4**, and **Apache Kafka 3.9.0**, containerized with **Docker** and deployed on **Microsoft Azure** over HTTPS.

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-6DB33F?style=flat-square&logo=spring&logoColor=white)
![React](https://img.shields.io/badge/React-Vite%206.4-61DAFB?style=flat-square&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?style=flat-square&logo=typescript&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-3.9.0-231F20?style=flat-square&logo=apachekafka&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white)
![Microsoft Azure](https://img.shields.io/badge/Microsoft%20Azure-Standard__B2ms-0078D4?style=flat-square&logo=microsoftazure&logoColor=white)
![HTTPS](https://img.shields.io/badge/TLS-Caddy%20%2F%20Let's%20Encrypt-1F883D?style=flat-square)

[**Live Demo**](https://hms-wtn-2300040449.indiasouthcentral.cloudapp.azure.com) · [**Source Code**](Capstone-Project/) · [**Project Documentation**](Capstone-Project/README.md) · [**API Collection**](Capstone-Project/postman/Hospital-Management.postman_collection.json) · [**Cloud Deployment Guide**](Capstone-Project/documentation/CLOUD-DEPLOYMENT.md)

</div>

---

## Project Overview

The **Hospital Management System (HMS)** digitizes core hospital administration workflows through a role-based web platform backed by independent Spring Boot microservices.

- **Problem Addressed:** Disconnected manual processes create friction across patient registration, doctor scheduling, appointment tracking, medical visit records, billing, and notifications.
- **Purpose & Users:** Connects **Administrators**, **Doctors**, and **Patients** through dedicated, JWT-protected portals.
- **Architecture Benefits:** Each domain service owns an isolated MySQL schema, registers dynamically with Eureka, communicates synchronously via OpenFeign (protected by Resilience4J circuit breakers), and emits asynchronous domain events over Apache Kafka.

> **Educational Prototype Disclaimer:** This application uses synthetic demonstration data only. It is not certified for real clinical use or healthcare regulatory compliance.

---

## Application Features

Implemented across the React frontend and six Spring Boot domain microservices:

### Administrator Portal
- Dashboard overview and reports (including CSV export)
- Patient management
- Doctor management
- Department management
- Appointment administration
- Billing management and payment status updates
- User management (doctor account provisioning and status toggling)
- Notifications and profile management

### Doctor Portal
- Assigned appointments dashboard
- Appointment status management
- Appointment calendar and availability schedule
- Assigned patients view
- Medical visit records creation and review
- Notifications and profile management

### Patient Portal
- Self-service account registration and login (`PATIENT` role only)
- Doctor browsing and department filtering
- Appointment booking, rescheduling, and cancellation
- Appointment history
- Permitted medical visit records
- Invoices, notifications, and profile management

> **Verification Note:** Public HTTPS end-to-end API verification has confirmed frontend loading, missing-JWT rejection (`401`), patient registration (`201`), login (`200`), `/api/auth/me` (`200`), `/api/departments` (`200`), own notification access (`200`), and cross-user denial (`403`). Full clinical UI walkthroughs across all three portals remain manually testable against the live deployment.

---

## System Architecture

```mermaid
flowchart TB
    User["End Users (Web Browser)"]

    subgraph Azure["Microsoft Azure VM (Ubuntu 24.04 LTS · Docker Compose · hms-net)"]
        Caddy["Caddy Reverse Proxy (Ports 80/443 · Let's Encrypt TLS)"]
        Frontend["React Frontend (Nginx SPA · /api Proxy)"]
        Gateway["Spring Cloud API Gateway (:8080 · JWT Filter)"]
        Eureka["Eureka Service Registry (:8761)"]

        subgraph Services["Spring Boot Microservices"]
            Auth["Auth Service (:8084)"]
            Patient["Patient Service (:8081)"]
            Doctor["Doctor Service (:8082)"]
            Appt["Appointment Service (:8083)"]
            Billing["Billing Service (:8085)"]
            Notif["Notification Service (:8086)"]
        end

        Kafka["Apache Kafka 3.9.0 (:9092)"]
        MySQL[("MySQL 8.4 (:3306 · 6 Isolated Schemas)")]
    end

    User -->|HTTPS| Caddy
    Caddy -->|HTTP| Frontend
    Frontend -->|/api/**| Gateway

    Gateway -->|Route + lb://| Auth
    Gateway -->|Route + lb://| Patient
    Gateway -->|Route + lb://| Doctor
    Gateway -->|Route + lb://| Appt
    Gateway -->|Route + lb://| Billing
    Gateway -->|Route + lb://| Notif

    Gateway -.->|Discovery| Eureka
    Auth -.->|Register| Eureka
    Patient -.->|Register| Eureka
    Doctor -.->|Register| Eureka
    Appt -.->|Register| Eureka
    Billing -.->|Register| Eureka
    Notif -.->|Register| Eureka

    Appt -->|OpenFeign + Resilience4J| Patient
    Appt -->|OpenFeign + Resilience4J| Doctor
    Billing -->|OpenFeign| Appt
    Billing -->|OpenFeign| Doctor

    Patient -->|patient-events| Kafka
    Appt -->|appointment-events| Kafka
    Billing -->|billing-events| Kafka
    Kafka -->|Consume| Billing
    Kafka -->|Consume| Notif

    Auth --> MySQL
    Patient --> MySQL
    Doctor --> MySQL
    Appt --> MySQL
    Billing --> MySQL
    Notif --> MySQL
```

---

## Technology Stack

| Category | Technologies |
| --- | --- |
| Frontend | React, TypeScript, Vite (`6.4.6`), React Router, Recharts, Lucide React |
| Backend | Java `25`, Spring Boot `4.2.1`, Spring Data JPA, Hibernate |
| Microservices | Spring Cloud `2026.0.0`, Eureka, API Gateway (WebFlux), OpenFeign |
| Security | Spring Security, HS256 JWT, BCrypt |
| Database | MySQL `8.4` (6 isolated schemas) |
| Event Streaming | Apache Kafka `3.9.0` (KRaft mode) |
| Fault Tolerance | Resilience4J (programmatic CircuitBreaker) |
| Testing | JUnit 5, Mockito, MockMvc (`@WebMvcTest`), Vitest, React Testing Library, Postman |
| Containerization | Docker, Docker Compose (multi-stage builds, non-root runtime user) |
| Cloud | Microsoft Azure (`Standard_B2ms`, `indiasouthcentral`) |
| Reverse Proxy | Caddy (TLS / Let's Encrypt), Nginx (SPA serving + `/api` proxy) |
| Version Control | Git, GitHub |

---

## Microservices Overview

All internal microservice, database, and broker ports stay strictly inside the private Docker network (`hms-net`) and are **not** publicly exposed.

| Service | Local Dev Port | Schema | Responsibility |
| --- | ---: | --- | --- |
| **API Gateway** | `8080` | — | Centralized routing (`lb://`), CORS, and JWT validation filter |
| **Eureka Server** | `8761` | — | Dynamic service registration and discovery |
| **Auth Service** | `8084` | `hospital_auth_db` | Registration, login, BCrypt hashing, JWT issuance, user management |
| **Patient Service** | `8081` | `hospital_patient_db` | Patient profiles and `PATIENT_REGISTERED` event publishing |
| **Doctor Service** | `8082` | `hospital_doctor_db` | Doctors, departments, and availability schedules |
| **Appointment Service** | `8083` | `hospital_appointment_db` | Booking, rescheduling, cancellation, visit records, circuit-broken Feign calls |
| **Billing Service** | `8085` | `hospital_billing_db` | Invoices, payment status, Kafka consumer/producer |
| **Notification Service** | `8086` | `hospital_notification_db` | Idempotent Kafka consumer and user-scoped notifications |

---

## Cloud Deployment

The Hospital Management System is independently hosted on **Microsoft Azure** (no dependency on a local workstation). Availability depends on cloud resource status and Azure for Students credits.

- **Provider:** Microsoft Azure
- **Region:** South Central India (`indiasouthcentral`)
- **Virtual Machine:** `Standard_B2ms` (2 vCPUs, 8 GB RAM, 64 GB Standard SSD)
- **Operating System:** Ubuntu 24.04 LTS
- **Orchestration:** Docker Compose (`docker-compose.prod.yml`)
- **HTTPS / TLS:** Caddy with Let's Encrypt certificates
- **Database & Messaging:** MySQL `8.4` and Apache Kafka `3.9.0` with persistent Docker volumes

### Recorded Deployment Verification
- **12** Docker containers running (`~3.3 GiB / 7.7 GiB` RAM used during verification)
- **7** Spring Cloud services registered in Eureka as `UP`
- **8** successful live public HTTPS and API checks (`200` `/login`, `401` missing JWT, `201` register, `200` login/`me`/`departments`/`notifications`, `403` cross-user access)

See the full guide: [Capstone-Project/documentation/CLOUD-DEPLOYMENT.md](Capstone-Project/documentation/CLOUD-DEPLOYMENT.md)

---

## API Documentation

Requests enter through the API Gateway at `/api/**`.

| Domain | Base Path | Key Operations |
| --- | --- | --- |
| Authentication | `/api/auth` | `POST /register`, `POST /login`, `POST /logout`, `GET /me`, `GET /users`, `POST /provision-doctor`, `PATCH /users/{id}/status`, `POST /change-password` |
| Patients | `/api/patients` | Patient CRUD operations |
| Doctors | `/api/doctors` | Doctor CRUD, department filter, `GET/POST /{id}/availability` |
| Departments | `/api/departments` | Department listing and creation |
| Appointments | `/api/appointments` | Booking, listing by patient/doctor, status updates, rescheduling |
| Medical Visits | `/api/visits` | `POST /`, `GET /patient/{patientId}`, `GET /doctor/{doctorId}` |
| Billing | `/api/billing` | `POST /`, `GET /`, `GET /patient/{patientId}`, `PATCH /{id}/pay` |
| Notifications | `/api/notifications` | User notification listing, unread count, mark as read |

- **Postman Collection:** [Capstone-Project/postman/Hospital-Management.postman_collection.json](Capstone-Project/postman/Hospital-Management.postman_collection.json)
- **Environment Template:** [Capstone-Project/postman/Local.postman_environment.json](Capstone-Project/postman/Local.postman_environment.json)

---

## Security and Reliability

- **Authentication:** HS256 JWT validation at the API Gateway and independently inside every domain microservice (`JwtAuthFilter`).
- **Password Storage:** BCrypt hashing via Spring Security.
- **Authorization:** Role-based access control (`ADMIN`, `DOCTOR`, `PATIENT`) and backend resource-ownership checks (for example, patients cannot read another patient's notifications or visit records). Public registration is locked to `PATIENT`.
- **Network Isolation:** Only ports `80` and `443` are exposed publicly via Caddy; MySQL, Kafka, Eureka, and all backend microservices stay on the private Docker network.
- **Fault Tolerance:** Programmatic Resilience4J `CircuitBreaker` guards `Appointment Service` → `Doctor Service` calls with HTTP `503` fallback.
- **Event Reliability:** Kafka event topics (`patient-events`, `appointment-events`, `billing-events`) with idempotent consumers.

---

## Testing and Verification

- **Backend (`.\mvnw.cmd test`):** `BUILD SUCCESS` across all **9/9** Maven modules (`api-gateway`, `auth-service`, `patient-service`, `doctor-service`, `appointment-service`, `billing-service`, `notification-service`, `eureka-server`, and parent POM) using JUnit 5, Mockito, and `@WebMvcTest` MockMvc.
- **Frontend (`npm test`):** **5/5** Vitest tests passed (`LoginPage.test.tsx`, `PortalRoutes.test.tsx`).
- **Production Build (`npm run build`):** `tsc && vite build` succeeded cleanly (`2904` modules transformed).
- **Live Cloud Verification:** Recorded `200`, `201`, `401`, and `403` responses against the Azure HTTPS endpoint.

See [Capstone-Project/TEST-REPORT.md](Capstone-Project/TEST-REPORT.md) for the full report.

---

## Local Installation and Setup

### Prerequisites
- Java `25` (JDK)
- Node.js `20+` and npm
- Docker Desktop (for MySQL `8.4` and Apache Kafka `3.9.0`)

### Steps
```powershell
git clone https://github.com/2300040449/WTN-FULL-STACK-PRACTISE.git
cd WTN-FULL-STACK-PRACTISE/Capstone-Project

# 1. Create local environment file and set DB passwords + a strong JWT_SECRET
Copy-Item .env.example .env

# 2. Start MySQL 8.4 and Apache Kafka
docker compose up -d

# 3. Launch Eureka, 6 microservices, API Gateway, and React frontend
.\scripts\start-all.ps1

# 4. Verify all services
.\scripts\health-check.ps1
```

Local URLs: Frontend `http://localhost:5173` · API Gateway `http://localhost:8080/api` · Eureka `http://localhost:8761`.  
Stop tracked local processes with `.\scripts\stop-all.ps1`.

---

## Repository Structure

```text
WTN-FULL-STACK-PRACTISE/
├── Backend/
├── Frontend/
├── Capstone-Project/
│   ├── backend/
│   ├── frontend/
│   ├── database/
│   ├── documentation/
│   ├── postman/
│   ├── scripts/
│   ├── Caddyfile
│   ├── docker-compose.yml
│   └── docker-compose.prod.yml
├── docs/
├── scripts/
└── README.md
```

---

## Wipro TalentNext Learning Track

In addition to the Hospital Management System capstone, this repository contains hands-on full-stack development exercises organized by track:

- **[Backend Engineering](Backend/):** Java, Spring Boot, REST APIs, Spring Data JPA, exception handling, testing, OpenAPI/Swagger, microservices, Eureka, API Gateway, Resilience4J, and Apache Kafka.
- **[Frontend Engineering](Frontend/):** React, JavaScript, Node.js, TypeScript, Angular, routing, forms, state management, and REST API integration.

---

## Author

**Developed by:** B. Bhanu Teja Bheemavaram  
**GitHub:** https://github.com/2300040449  
*Wipro TalentNext Full Stack Development Capstone Project*
