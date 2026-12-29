package com.hms.billing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hms.billing.client.AppointmentFeignClient;
import com.hms.billing.client.DoctorFeignClient;
import com.hms.billing.model.Invoice;
import com.hms.billing.repository.InvoiceRepository;
import com.hms.billing.service.BillingService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {
    @Mock private InvoiceRepository repository;
    @Mock private AppointmentFeignClient appointmentClient;
    @Mock private DoctorFeignClient doctorClient;
    @InjectMocks private BillingService service;

    @Test
    void shouldVerifyCompletedAppointmentFetchFeeAndRejectDuplicate() {
        Invoice inv = new Invoice();
        inv.setAppointmentId(5L);
        inv.setPatientId(1L);
        inv.setConsultationFee(BigDecimal.ZERO);
        inv.setAdditionalCharges(new BigDecimal("150.50"));
        inv.setDiscount(new BigDecimal("50.00"));

        when(repository.existsByAppointmentId(5L)).thenReturn(false);
        when(appointmentClient.getAppointmentById(5L))
                .thenReturn(Map.of("appointmentId", 5L, "doctorId", 2L, "appointmentStatus", "COMPLETED"));
        when(doctorClient.getDoctorById(2L))
                .thenReturn(Map.of("doctorId", 2L, "consultationFee", "500.00"));
        when(repository.save(any(Invoice.class))).thenAnswer(i -> i.getArgument(0));

        Invoice saved = service.generate(inv);
        assertEquals(new BigDecimal("600.50"), saved.getTotalAmount());
        assertEquals("PENDING", saved.getPaymentStatus());
        verify(appointmentClient).getAppointmentById(5L);
        verify(doctorClient).getDoctorById(2L);

        when(repository.existsByAppointmentId(5L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.generate(inv));
    }

    @Test
    void shouldRejectInvoiceForNonCompletedAppointment() {
        Invoice inv = new Invoice();
        inv.setAppointmentId(6L);
        when(repository.existsByAppointmentId(6L)).thenReturn(false);
        when(appointmentClient.getAppointmentById(6L))
                .thenReturn(Map.of("appointmentId", 6L, "appointmentStatus", "PENDING"));
        assertThrows(IllegalStateException.class, () -> service.generate(inv));
    }
}
