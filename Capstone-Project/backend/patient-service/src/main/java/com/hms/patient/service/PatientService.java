package com.hms.patient.service;

import com.hms.patient.model.Patient;
import com.hms.patient.repository.PatientRepository;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository repository;

    public PatientService(PatientRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Patient register(Patient patient) {
        if (repository.existsByEmailIgnoreCase(patient.getEmail().trim())) {
            throw new IllegalStateException("Patient email already registered: " + patient.getEmail());
        }
        patient.setPatientId(null);
        patient.setPatientCode("PAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        patient.setEmail(patient.getEmail().trim());
        patient.setStatus(Patient.Status.ACTIVE);
        patient.setCreatedAt(Instant.now());
        patient.setUpdatedAt(Instant.now());
        return repository.save(patient);
    }

    @Transactional(readOnly = true)
    public Page<Patient> listAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Patient getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Patient not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Patient> search(String query, Pageable pageable) {
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(query, query, pageable);
    }

    @Transactional
    public Patient update(Long id, Patient req) {
        Patient existing = getById(id);
        if (repository.existsByEmailIgnoreCaseAndPatientIdNot(req.getEmail().trim(), id)) {
            throw new IllegalStateException("Patient email already registered: " + req.getEmail());
        }
        existing.setFirstName(req.getFirstName().trim());
        existing.setLastName(req.getLastName().trim());
        existing.setDateOfBirth(req.getDateOfBirth());
        existing.setGender(req.getGender());
        existing.setBloodGroup(req.getBloodGroup());
        existing.setEmail(req.getEmail().trim());
        existing.setPhoneNumber(req.getPhoneNumber().trim());
        existing.setAddress(req.getAddress());
        existing.setUpdatedAt(Instant.now());
        return repository.save(existing);
    }

    @Transactional
    public Patient deactivate(Long id) {
        Patient existing = getById(id);
        existing.setStatus(Patient.Status.INACTIVE);
        existing.setUpdatedAt(Instant.now());
        return repository.save(existing);
    }
}
