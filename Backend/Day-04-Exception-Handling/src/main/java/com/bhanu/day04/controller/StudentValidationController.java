package com.bhanu.day04.controller;

import com.bhanu.day04.exception.DuplicateStudentException;
import com.bhanu.day04.exception.InvalidMarksException;
import com.bhanu.day04.exception.StudentNotFoundException;
import com.bhanu.day04.model.StudentRequest;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
public class StudentValidationController {
    private final Map<Long, StudentRequest> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody StudentRequest req) {
        if (req.getMarks() < 0 || req.getMarks() > 100) {
            throw new InvalidMarksException(req.getMarks());
        }
        boolean duplicate = store.values().stream()
                .anyMatch(s -> s.getEmail().equalsIgnoreCase(req.getEmail()));
        if (duplicate) {
            throw new DuplicateStudentException(req.getEmail());
        }
        long id = seq.getAndIncrement();
        store.put(id, req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("studentId", id, "studentName", req.getStudentName(), "email", req.getEmail(), "marks", req.getMarks()));
    }

    @GetMapping("/{id}")
    public StudentRequest getById(@PathVariable Long id) {
        StudentRequest found = store.get(id);
        if (found == null) throw new StudentNotFoundException(id);
        return found;
    }
}
