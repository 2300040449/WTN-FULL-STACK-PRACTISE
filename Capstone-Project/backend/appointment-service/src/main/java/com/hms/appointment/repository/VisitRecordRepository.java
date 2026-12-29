package com.hms.appointment.repository;

import com.hms.appointment.model.VisitRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRecordRepository extends JpaRepository<VisitRecord, Long> {
    List<VisitRecord> findByPatientId(Long patientId);
    List<VisitRecord> findByDoctorId(Long doctorId);
    boolean existsByAppointmentId(Long appointmentId);
}
