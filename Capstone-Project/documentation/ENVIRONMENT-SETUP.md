# HMS Environment Setup & Compatibility Decisions

## Detected Workstation Environment
- **OS:** Microsoft Windows 11 Home (64-bit, Build `26300`)
- **Java:** Eclipse Temurin OpenJDK `25.0.5.1+2-LTS` (`javac 25.0.5.1`)
- **Node.js / npm:** `v24.19.0` (Maintenance LTS) / `11.17.0`
- **Git:** `2.55.0.windows.5`
- **MySQL:** `8.4.9` installed (manual **MySQL 8.4 Configurator** service setup pending)
- **Docker / Compose / Kafka:** Not installed locally (live container/broker checks marked `BLOCKED`)

## Selected Technology Matrix
| Layer | Version | Reason |
| --- | --- | --- |
| **Java** | `25` | Matches verified system JDK |
| **Spring Boot** | `4.2.1` | Latest stable, verified in workspace |
| **Spring Cloud** | `2026.0.0` | Compatible release train (*Paddington*) for Spring Boot `4.2.x` |
| **Database** | MySQL `8.4` / H2 `2.5.252` (tests) | Separate schema per microservice |
| **Frontend** | React + TypeScript + Vite + Tailwind CSS | Modern fast tooling |
