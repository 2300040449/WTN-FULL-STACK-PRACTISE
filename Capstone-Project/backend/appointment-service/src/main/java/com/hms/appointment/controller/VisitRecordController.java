package com.hms.appointment.controller;

import com.hms.appointment.model.VisitRecord;
import com.hms.appointment.repository.VisitRecordRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/visits")
public class VisitRecordController {

    private final VisitRecordRepository repository;

    public VisitRecordController(VisitRecordRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<VisitRecord> create(@Valid @RequestBody VisitRecord record, HttpServletRequest req) {
        String role = String.valueOf(req.getAttribute("hmsUserRole"));
        if (!"DOCTOR".equals(role)) {
            throw new SecurityException("Only doctors can create medical visit records");
        }
        if (repository.existsByAppointmentId(record.getAppointmentId())) {
            throw new IllegalStateException("Visit record already exists for appointment: " + record.getAppointmentId());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(record));
    }

    @GetMapping("/patient/{patientId}")
    public List<VisitRecord> byPatient(@PathVariable Long patientId, HttpServletRequest req) {
        Long authUserId = (Long) req.getAttribute("hmsUserId");
        String role = String.valueOf(req.getAttribute("hmsUserRole"));
        if ("PATIENT".equals(role) && !patientId.equals(authUserId)) {
            throw new SecurityException("Patients can only view their own visit records");
        }
        if (!"PATIENT".equals(role) && !"DOCTOR".equals(role)) {
            throw new SecurityException("Unauthorized access to medical visit records");
        }
        return repository.findByPatientId(patientId);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<VisitRecord> byDoctor(@PathVariable Long doctorId, HttpServletRequest req) {
        String role = String.valueOf(req.getAttribute("hmsUserRole"));
        if (!"DOCTOR".equals(role)) {
            throw new SecurityException("Only doctors can view doctor visit records");
        }
        return repository.findByDoctorId(doctorId);
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> forbidden(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", ex.getMessage()));
    }
}
