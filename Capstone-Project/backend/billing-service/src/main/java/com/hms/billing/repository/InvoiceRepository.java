package com.hms.billing.repository;

import com.hms.billing.model.Invoice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    boolean existsByAppointmentId(Long appointmentId);
    List<Invoice> findByPatientId(Long patientId);
}
