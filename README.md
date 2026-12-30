# WTN Full Stack Practice (Wipro TalentNext)

### Live Demo — Hospital Management System (Azure Cloud HTTPS)
- **Live Website:** https://hms-wtn-2300040449.indiasouthcentral.cloudapp.azure.com
- **Hosted On:** Microsoft Azure for Students (`Standard_B2ms`, 2 vCPUs, 8 GB RAM, `indiasouthcentral`) — full Docker Compose stack (React/Nginx, Caddy TLS, API Gateway, Eureka, 6 Spring Boot microservices, MySQL 8.4, Apache Kafka 3.9.0).
- **Deployment Docs:** [Capstone-Project/documentation/CLOUD-DEPLOYMENT.md](Capstone-Project/documentation/CLOUD-DEPLOYMENT.md)

A clean, logically classified repository containing the complete **Wipro TalentNext Full Stack Development** hands-on lab exercises organized into **Backend**, **Frontend**, and the integrated **Capstone-Project (Hospital Management System)**.

---

## Repository Structure

```text
WTN-Fullstack-Practise/
├── Backend/                               # Days 01–13 (Java, Spring Boot, JPA, Microservices, Kafka)
│   ├── Day-01-Spring-REST/
│   ├── Day-02-Spring-Data-JPA/
│   ├── Day-03-JPA-Advanced/
│   ├── Day-04-Exception-Handling/
│   ├── Day-05-Spring-Testing/
│   ├── Day-06-OpenAPI-Swagger/
│   ├── Day-07-Monolithic-Architecture/
│   ├── Day-08-Microservices/
│   ├── Day-09-Eureka-Service-Discovery/
│   ├── Day-10-Spring-Cloud-Gateway/
│   ├── Day-11-Resilience4J/
│   ├── Day-12-Apache-Kafka/
│   └── Day-13-GenAI-Backend-Evaluation/
├── Frontend/                              # Days 14–22 (React + Node.js) & Days 24–33 (TypeScript + Angular)
│   ├── Day-14-React-Setup/
│   ├── Day-15-React-Components/
│   ├── Day-16-React-Props-State/
│   ├── Day-17-React-Events-Refs-Lifecycle/
│   ├── Day-18-React-Forms/
│   ├── Day-19-React-HOC-Render-Props/
│   ├── Day-20-React-Context-Router/
│   ├── Day-21-React-Routing-NodeJS/
│   ├── Day-22-React-Backend-Integration/
│   ├── Day-24-TypeScript/
│   ├── Day-25-Angular-CLI/
│   ├── Day-26-Angular-Data-Binding/
│   ├── Day-27-Angular-Directives-Pipes/
│   ├── Day-28-Angular-Component-Communication/
│   ├── Day-29-Angular-Lifecycle/
│   ├── Day-30-Angular-Services-DI/
│   ├── Day-31-Angular-Routing-REST/
│   ├── Day-32-Angular-Forms/
│   └── Day-33-Angular-Material/
├── Capstone-Project/                      # Campus360 — Integrated Full Stack Application
├── docs/
│   └── environment-setup.md
├── scripts/
│   └── check-environment.ps1
├── .gitignore
├── ENVIRONMENT-SETUP.md
├── EXERCISE-TRACKER.md
├── TEST-REPORT.md
└── README.md
```

---

## Quick Navigation

- **Exercise Progress Ledger:** [EXERCISE-TRACKER.md](EXERCISE-TRACKER.md)
- **Environment & Compatibility:** [ENVIRONMENT-SETUP.md](ENVIRONMENT-SETUP.md) | [docs/environment-setup.md](docs/environment-setup.md)
- **Test & Verification Report:** [TEST-REPORT.md](TEST-REPORT.md)
- **Backend Track:** [`Backend/`](Backend/) (`Day-01` through `Day-13`)
- **Frontend Track:** [`Frontend/`](Frontend/) (`Day-14`–`Day-22` React/Node.js, `Day-24`–`Day-33` TypeScript/Angular)
- **Capstone Project:** [`Capstone-Project/`](Capstone-Project/)

---

## Quick Start — Day 01 (Spring Boot + H2)

```powershell
cd Backend\Day-01-Spring-REST
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

- **REST API:** `http://localhost:8080/students`
- **H2 Console:** `http://localhost:8080/h2-console` (`jdbc:h2:mem:studentdb`, user `sa`, blank password)
- **Postman Collection:** `Backend/Day-01-Spring-REST/postman/Student-Management-API.postman_collection.json`

## Environment Check

```powershell
.\scripts\check-environment.ps1
```
