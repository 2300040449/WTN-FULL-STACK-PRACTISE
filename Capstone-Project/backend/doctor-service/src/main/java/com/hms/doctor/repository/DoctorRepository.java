package com.hms.doctor.repository;

import com.hms.doctor.model.Doctor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    boolean existsByEmailIgnoreCase(String email);
    List<Doctor> findByDepartmentId(Long departmentId);
    List<Doctor> findBySpecializationIgnoreCase(String specialization);
}
