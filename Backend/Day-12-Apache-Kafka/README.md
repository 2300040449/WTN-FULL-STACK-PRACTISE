# Day 12 — Event-Driven Microservices using Apache Kafka

## Workflow
`Student Registration` → `Kafka Producer` → `student-events` topic → `Kafka Consumer` → `Marks Service`

## Starting Kafka (when Docker is installed)
```powershell
docker compose up -d
```
*(Live broker verification is currently **BLOCKED** — Docker Desktop and local Kafka are not installed on this machine.)*
