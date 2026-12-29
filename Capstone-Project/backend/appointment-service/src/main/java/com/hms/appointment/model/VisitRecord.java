package com.hms.appointment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "medical_visit_records")
public class VisitRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long visitId;

    @NotNull @Column(nullable = false, unique = true)
    private Long appointmentId;

    @NotNull @Column(nullable = false)
    private Long patientId;

    @NotNull @Column(nullable = false)
    private Long doctorId;

    private LocalDate visitDate = LocalDate.now();

    @Column(length = 1000)
    private String doctorNotes;

    @Column(length = 500)
    private String recordedDiagnosis;

    @Column(length = 1000)
    private String treatmentNotes;

    private LocalDate followUpDate;
    private Instant createdAt = Instant.now();

    public VisitRecord() {}

    public Long getVisitId() { return visitId; }
    public void setVisitId(Long visitId) { this.visitId = visitId; }
    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }
    public String getDoctorNotes() { return doctorNotes; }
    public void setDoctorNotes(String doctorNotes) { this.doctorNotes = doctorNotes; }
    public String getRecordedDiagnosis() { return recordedDiagnosis; }
    public void setRecordedDiagnosis(String recordedDiagnosis) { this.recordedDiagnosis = recordedDiagnosis; }
    public String getTreatmentNotes() { return treatmentNotes; }
    public void setTreatmentNotes(String treatmentNotes) { this.treatmentNotes = treatmentNotes; }
    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
    public Instant getCreatedAt() { return createdAt; }
}
