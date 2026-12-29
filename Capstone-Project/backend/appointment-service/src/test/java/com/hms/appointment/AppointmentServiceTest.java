package com.hms.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hms.appointment.client.PatientFeignClient;
import com.hms.appointment.exception.DoctorUnavailableException;
import com.hms.appointment.model.Appointment;
import com.hms.appointment.repository.AppointmentRepository;
import com.hms.appointment.service.AppointmentService;
import com.hms.appointment.service.DoctorAvailabilityClient;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock private AppointmentRepository repository;
    @Mock private PatientFeignClient patientClient;
    @Mock private DoctorAvailabilityClient doctorAvailabilityClient;
    @InjectMocks private AppointmentService service;

    @Test
    void shouldVerifyPatientAndDoctorViaClientsBeforeBooking() {
        Appointment valid = new Appointment();
        valid.setPatientId(1L);
        valid.setDoctorId(2L);
        valid.setAppointmentDate(LocalDate.now().plusDays(1));
        valid.setStartTime(LocalTime.of(10, 0));

        when(patientClient.getPatientById(1L)).thenReturn(Map.of("patientId", 1L, "status", "ACTIVE"));
        when(doctorAvailabilityClient.getDoctor(2L)).thenReturn(Map.of("doctorId", 2L, "availabilityStatus", "AVAILABLE"));
        when(repository.existsByDoctorIdAndAppointmentDateAndStartTimeAndAppointmentStatusNot(
                2L, valid.getAppointmentDate(), valid.getStartTime(), Appointment.Status.CANCELLED)).thenReturn(false);
        when(repository.save(any(Appointment.class))).thenAnswer(i -> i.getArgument(0));

        Appointment saved = service.book(valid);
        assertEquals(Appointment.Status.PENDING, saved.getAppointmentStatus());
        verify(patientClient).getPatientById(1L);
        verify(doctorAvailabilityClient).getDoctor(2L);
    }

    @Test
    void shouldDistinguishDoctorServiceOutageFromDoctorUnavailable() {
        Appointment valid = new Appointment();
        valid.setPatientId(1L);
        valid.setDoctorId(2L);
        valid.setAppointmentDate(LocalDate.now().plusDays(1));
        valid.setStartTime(LocalTime.of(11, 0));

        when(patientClient.getPatientById(1L)).thenReturn(Map.of("patientId", 1L, "status", "ACTIVE"));
        doThrow(new DoctorUnavailableException("Service down", new RuntimeException("timeout")))
                .when(doctorAvailabilityClient).getDoctor(2L);
        assertThrows(DoctorUnavailableException.class, () -> service.book(valid));

        doReturn(Map.of("doctorId", 2L, "availabilityStatus", "UNAVAILABLE"))
                .when(doctorAvailabilityClient).getDoctor(2L);
        assertThrows(IllegalStateException.class, () -> service.book(valid));

        verify(repository, never()).save(any(Appointment.class));
    }

    @Test
    void shouldRejectPastDateAndCancelExisting() {
        Appointment past = new Appointment();
        past.setAppointmentDate(LocalDate.now().minusDays(1));
        past.setStartTime(LocalTime.of(10, 0));
        assertThrows(IllegalArgumentException.class, () -> service.book(past));

        Appointment existing = new Appointment();
        existing.setAppointmentId(10L);
        when(repository.findById(10L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Appointment.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals(Appointment.Status.CANCELLED, service.updateStatus(10L, Appointment.Status.CANCELLED).getAppointmentStatus());
    }
}
