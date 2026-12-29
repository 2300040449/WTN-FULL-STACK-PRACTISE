package com.hms.doctor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.hms.doctor.model.Department;
import com.hms.doctor.model.Doctor;
import com.hms.doctor.repository.DepartmentRepository;
import com.hms.doctor.repository.DoctorRepository;
import com.hms.doctor.service.DoctorService;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {
    @Mock private DoctorRepository doctorRepo;
    @Mock private DepartmentRepository deptRepo;
    @InjectMocks private DoctorService service;

    @Test
    void shouldCreateDoctorAndDepartment() {
        Doctor doc = new Doctor();
        doc.setEmail("doc@hms.local");
        doc.setFirstName("Meera");
        when(doctorRepo.existsByEmailIgnoreCase("doc@hms.local")).thenReturn(false);
        when(doctorRepo.save(any(Doctor.class))).thenReturn(doc);
        assertEquals("Meera", service.createDoctor(doc).getFirstName());

        Department dept = new Department("Cardiology", "Heart care");
        when(deptRepo.existsByDepartmentNameIgnoreCase("Cardiology")).thenReturn(false);
        when(deptRepo.save(any(Department.class))).thenReturn(dept);
        assertEquals("Cardiology", service.createDepartment(dept).getDepartmentName());
    }

    @Test
    void shouldThrowWhenDoctorMissing() {
        when(doctorRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.getDoctor(99L));
    }
}
