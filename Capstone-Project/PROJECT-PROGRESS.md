# Hospital Management System — Project Progress

## Verified Checkpoint (2026-12-29) — ALL 11/11 LIVE & UP
- **Live Stack:** `11/11` components **UP** (`Eureka :8761`, `API Gateway :8080`, `Patient :8081`, `Doctor :8082`, `Appointment :8083`, `Auth :8084`, `Billing :8085`, `Notification :8086`, `MySQL 8.4 :3306`, `Kafka 3.9 :9092`, `React :5173`).
- **Eureka Registry:** `7/7` Spring Cloud apps registered as `UP`.
- **Live Fixes Applied:**
  - Switched `ddl-auto` from `validate` to `update` across all 6 domain services and added `hms.jwt` / `spring.kafka.bootstrap-servers`.
  - Added typed `KafkaProducerConfig` beans in `patient-service`, `appointment-service`, and `billing-service`.
  - Added `@Autowired` to `DoctorAvailabilityClient(DoctorFeignClient)` in `appointment-service`.
  - Updated `api-gateway/src/main/resources/application.yml` to Spring Cloud 2026 prefix `spring.cloud.gateway.server.webflux` with `globalcors` (`http://localhost:5173`) and `hms.jwt`.
  - Fixed `/invoices` → `/billing` in `frontend/src/pages/admin/AdminReportsPage.tsx`.
  - Added `Capstone-Project/logs/` and `Capstone-Project/.hms-pids.json` to root `.gitignore`.
- **Live Gateway E2E & Security:** `7/7` Gateway tests passed (`401`, `201`, `200`, `403` cross-user/RBAC) + direct-service `401`/`403` verified.
- **Automated Tests:** Backend `9/9` Maven modules `BUILD SUCCESS` (`01:24 min`); Frontend Vitest `5/5` passed; Vite build `2904 modules` (`23.82s`).
- **GitHub:** Verified remote `origin = https://github.com/2300040449/WTN-FULL-STACK-PRACTISE.git` on `main`. Not committed or pushed yet (awaiting approval).
