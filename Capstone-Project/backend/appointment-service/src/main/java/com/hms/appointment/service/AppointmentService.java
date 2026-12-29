package com.hms.appointment.service;

import com.hms.appointment.client.PatientFeignClient;
import com.hms.appointment.model.Appointment;
import com.hms.appointment.repository.AppointmentRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private final AppointmentRepository repository;
    private final PatientFeignClient patientClient;
    private final DoctorAvailabilityClient doctorAvailabilityClient;

    public AppointmentService(
            AppointmentRepository repository,
            PatientFeignClient patientClient,
            DoctorAvailabilityClient doctorAvailabilityClient) {
        this.repository = repository;
        this.patientClient = patientClient;
        this.doctorAvailabilityClient = doctorAvailabilityClient;
    }

    @Transactional
    public Appointment book(Appointment request) {
        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Appointment date cannot be in the past");
        }

        // 1. Verify patient exists and is ACTIVE via OpenFeign
        Map<String, Object> patient = patientClient.getPatientById(request.getPatientId());
        if (patient == null || !"ACTIVE".equalsIgnoreCase(String.valueOf(patient.get("status")))) {
            throw new IllegalStateException("Patient is not active or does not exist: " + request.getPatientId());
        }

        // 2. Verify doctor exists and is AVAILABLE via Resilience4J-protected DoctorAvailabilityClient
        // Service outage throws DoctorUnavailableException (HTTP 503);
        // Doctor marked UNAVAILABLE throws IllegalStateException (HTTP 409).
        Map<String, Object> doctor = doctorAvailabilityClient.getDoctor(request.getDoctorId());
        if (!"AVAILABLE".equalsIgnoreCase(String.valueOf(doctor.get("availabilityStatus")))) {
            throw new IllegalStateException("Doctor is not currently available: " + request.getDoctorId());
        }

        // 3. Check double-booking overlap
        boolean conflict = repository.existsByDoctorIdAndAppointmentDateAndStartTimeAndAppointmentStatusNot(
                request.getDoctorId(),
                request.getAppointmentDate(),
                request.getStartTime(),
                Appointment.Status.CANCELLED);
        if (conflict) {
            throw new IllegalStateException("Doctor already has an appointment at this date and time");
        }

        request.setAppointmentId(null);
        request.setAppointmentStatus(Appointment.Status.PENDING);
        return repository.save(request);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAll() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Appointment getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Appointment> byPatient(Long patientId) { return repository.findByPatientId(patientId); }

    @Transactional(readOnly = true)
    public List<Appointment> byDoctor(Long doctorId) { return repository.findByDoctorId(doctorId); }

    @Transactional
    public Appointment updateStatus(Long id, Appointment.Status status) {
        Appointment existing = getById(id);
        existing.setAppointmentStatus(status);
        return repository.save(existing);
    }

    @Transactional
    public Appointment reschedule(Long id, LocalDate newDate, LocalTime newTime) {
        if (newDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Rescheduled date cannot be in the past");
        }
        Appointment existing = getById(id);
        boolean conflict = repository.existsByDoctorIdAndAppointmentDateAndStartTimeAndAppointmentStatusNot(
                existing.getDoctorId(), newDate, newTime, Appointment.Status.CANCELLED);
        if (conflict) {
            throw new IllegalStateException("Selected slot is already booked");
        }
        existing.setAppointmentDate(newDate);
        existing.setStartTime(newTime);
        existing.setAppointmentStatus(Appointment.Status.RESCHEDULED);
        return repository.save(existing);
    }
}
