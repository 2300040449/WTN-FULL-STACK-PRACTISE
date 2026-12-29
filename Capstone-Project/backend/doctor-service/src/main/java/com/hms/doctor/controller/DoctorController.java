package com.hms.doctor.controller;

import com.hms.doctor.model.Department;
import com.hms.doctor.model.Doctor;
import com.hms.doctor.model.DoctorAvailability;
import com.hms.doctor.repository.DoctorAvailabilityRepository;
import com.hms.doctor.service.DoctorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DoctorController {
    private final DoctorService service;
    private final DoctorAvailabilityRepository availabilityRepo;

    public DoctorController(DoctorService service, DoctorAvailabilityRepository availabilityRepo) {
        this.service = service;
        this.availabilityRepo = availabilityRepo;
    }

    @PostMapping("/api/doctors")
    public ResponseEntity<Doctor> createDoctor(@Valid @RequestBody Doctor doctor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDoctor(doctor));
    }

    @GetMapping("/api/doctors")
    public List<Doctor> listDoctors() { return service.listDoctors(); }

    @GetMapping("/api/doctors/{id}")
    public Doctor getDoctor(@PathVariable Long id) { return service.getDoctor(id); }

    @GetMapping("/api/doctors/department/{deptId}")
    public List<Doctor> byDepartment(@PathVariable Long deptId) { return service.byDepartment(deptId); }

    @PostMapping("/api/departments")
    public ResponseEntity<Department> createDepartment(@Valid @RequestBody Department dept) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDepartment(dept));
    }

    @GetMapping("/api/departments")
    public List<Department> listDepartments() { return service.listDepartments(); }

    @GetMapping("/api/doctors/{id}/availability")
    public List<DoctorAvailability> getAvailability(@PathVariable Long id) {
        return availabilityRepo.findByDoctorId(id);
    }

    @PostMapping("/api/doctors/{id}/availability")
    public ResponseEntity<DoctorAvailability> addAvailability(
            @PathVariable Long id,
            @Valid @RequestBody DoctorAvailability availability) {
        availability.setDoctorId(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(availabilityRepo.save(availability));
    }
}
