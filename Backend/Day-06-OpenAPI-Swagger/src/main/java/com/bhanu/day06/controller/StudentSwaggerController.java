package com.bhanu.day06.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
@Tag(name = "Student Management", description = "CRUD APIs documented with OpenAPI 3 / Swagger UI")
public class StudentSwaggerController {

    private final List<Map<String, Object>> students = new ArrayList<>();

    @Operation(summary = "List all students", description = "Returns all student records currently stored.")
    @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    @GetMapping
    public List<Map<String, Object>> getAll() {
        return students;
    }

    @Operation(summary = "Get student by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student found"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(
            @Parameter(description = "Student ID", example = "1") @PathVariable Long id) {
        return students.stream()
                .filter(s -> id.equals(((Number) s.get("studentId")).longValue()))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new student")
    @ApiResponse(responseCode = "201", description = "Student created")
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> student) {
        students.add(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @Operation(summary = "Update an existing student")
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id, @RequestBody Map<String, Object> student) {
        return ResponseEntity.ok(student);
    }

    @Operation(summary = "Delete a student by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        students.removeIf(s -> id.equals(((Number) s.get("studentId")).longValue()));
        return ResponseEntity.noContent().build();
    }
}
