# Day 11 — Circuit Breaker using Resilience4J

## States Demonstrated
- **CLOSED:** Normal traffic flows to `course-service`.
- **OPEN:** Triggered when failure rate ≥ `50%` over sliding window of `5` calls. Immediately returns `courseFallback(...)`.
- **HALF_OPEN:** After `10s`, allows `2` trial calls to check if `course-service` recovered.

See `src/main/java/com/bhanu/day11/CourseClientService.java` and `src/main/resources/application.properties`.
