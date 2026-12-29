package com.hms.patient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hms.patient.model.Patient;
import com.hms.patient.repository.PatientRepository;
import com.hms.patient.service.PatientService;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock private PatientRepository repository;
    @InjectMocks private PatientService service;

    @Test
    void shouldRegisterPatientWithGeneratedCode() {
        Patient req = new Patient();
        req.setFirstName("Aarav");
        req.setLastName("Sharma");
        req.setDateOfBirth(LocalDate.of(2000, 5, 10));
        req.setGender("MALE");
        req.setEmail("aarav@example.com");
        req.setPhoneNumber("9876543210");

        when(repository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(repository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        Patient saved = service.register(req);
        assertTrue(saved.getPatientCode().startsWith("PAT-"));
        assertEquals(Patient.Status.ACTIVE, saved.getStatus());
        verify(repository).save(any(Patient.class));
    }

    @Test
    void shouldRejectDuplicateEmailAndMissingPatient() {
        Patient req = new Patient();
        req.setEmail("dup@example.com");
        when(repository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.register(req));

        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.getById(99L));
    }
}
