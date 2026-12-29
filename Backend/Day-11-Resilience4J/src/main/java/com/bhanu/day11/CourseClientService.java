package com.bhanu.day11;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CourseClientService {

    @CircuitBreaker(name = "courseService", fallbackMethod = "courseFallback")
    public Map<String, Object> fetchCourse(Long courseId, boolean simulateFailure) {
        if (simulateFailure) {
            throw new RuntimeException("Course Service unavailable");
        }
        return Map.of("courseId", courseId, "title", "Java Full Stack", "status", "AVAILABLE");
    }

    public Map<String, Object> courseFallback(Long courseId, boolean simulateFailure, Throwable ex) {
        return Map.of(
                "courseId", courseId,
                "title", "Unavailable (cached/fallback)",
                "status", "FALLBACK",
                "reason", ex.getMessage());
    }
}
