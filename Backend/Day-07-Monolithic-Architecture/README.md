# Day 07 — Introduction to Microservices (Monolithic Architecture)

## Exercises Covered
1. **Monolithic Application:** Single Spring Boot app containing `Student`, `Course`, `Marks`, and `Department` modules.
2. **Module Dependencies:**
   - `Marks` depends on `Student` and `Course`
   - `Student` depends on `Department`
3. **Architecture Diagram:**

```mermaid
flowchart TD
    Client["Client / Postman"] --> App["Monolithic Spring Boot App (:8080)"]
    subgraph App
        S["Student Module"]
        C["Course Module"]
        M["Marks Module"]
        D["Department Module"]
        S --> D
        M --> S
        M --> C
    end
    App --> DB[("Single Shared Database")]
```

4. **Monolith vs Microservices:**
   | Aspect | Monolith | Microservices |
   | --- | --- | --- |
   | Deployment | Single JAR/WAR | Independent services |
   | Scaling | Scale entire app | Scale only busy services |
   | Fault isolation | One crash can affect all | Failures isolated with Circuit Breakers |
   | Complexity | Low initially | Higher (discovery, gateway, Kafka) |
