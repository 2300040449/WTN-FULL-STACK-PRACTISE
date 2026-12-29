package com.hms.doctor.service;

import com.hms.doctor.model.Department;
import com.hms.doctor.model.Doctor;
import com.hms.doctor.repository.DepartmentRepository;
import com.hms.doctor.repository.DoctorRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepo;
    private final DepartmentRepository deptRepo;

    public DoctorService(DoctorRepository doctorRepo, DepartmentRepository deptRepo) {
        this.doctorRepo = doctorRepo;
        this.deptRepo = deptRepo;
    }

    public Doctor createDoctor(Doctor doctor) {
        if (doctorRepo.existsByEmailIgnoreCase(doctor.getEmail())) {
            throw new IllegalStateException("Doctor email already exists: " + doctor.getEmail());
        }
        return doctorRepo.save(doctor);
    }

    public List<Doctor> listDoctors() { return doctorRepo.findAll(); }

    public Doctor getDoctor(Long id) {
        return doctorRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + id));
    }

    public List<Doctor> byDepartment(Long deptId) { return doctorRepo.findByDepartmentId(deptId); }

    public List<Doctor> bySpecialization(String spec) { return doctorRepo.findBySpecializationIgnoreCase(spec); }

    public Department createDepartment(Department dept) {
        if (deptRepo.existsByDepartmentNameIgnoreCase(dept.getDepartmentName())) {
            throw new IllegalStateException("Department already exists: " + dept.getDepartmentName());
        }
        return deptRepo.save(dept);
    }

    public List<Department> listDepartments() { return deptRepo.findAll(); }
}
