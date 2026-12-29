package com.hms.appointment.repository;

import com.hms.appointment.model.Appointment;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorIdAndAppointmentDateAndStartTimeAndAppointmentStatusNot(
            Long doctorId, LocalDate date, LocalTime startTime, Appointment.Status excludedStatus);
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorId(Long doctorId);
}
