package com.hms.billing.service;

import com.hms.billing.client.AppointmentFeignClient;
import com.hms.billing.client.DoctorFeignClient;
import com.hms.billing.model.Invoice;
import com.hms.billing.repository.InvoiceRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingService {

    private final InvoiceRepository repository;
    private final AppointmentFeignClient appointmentClient;
    private final DoctorFeignClient doctorClient;

    public BillingService(
            InvoiceRepository repository,
            AppointmentFeignClient appointmentClient,
            DoctorFeignClient doctorClient) {
        this.repository = repository;
        this.appointmentClient = appointmentClient;
        this.doctorClient = doctorClient;
    }

    @Transactional
    public Invoice generate(Invoice invoice) {
        if (repository.existsByAppointmentId(invoice.getAppointmentId())) {
            throw new IllegalStateException("Invoice already exists for appointment: " + invoice.getAppointmentId());
        }

        // Verify appointment exists and is COMPLETED via OpenFeign
        Map<String, Object> appointment = appointmentClient.getAppointmentById(invoice.getAppointmentId());
        if (appointment == null || !"COMPLETED".equalsIgnoreCase(String.valueOf(appointment.get("appointmentStatus")))) {
            throw new IllegalStateException("Invoice can only be generated for COMPLETED appointments");
        }

        // Retrieve consultation fee from Doctor Service if not explicitly provided
        if (invoice.getConsultationFee() == null || invoice.getConsultationFee().compareTo(BigDecimal.ZERO) == 0) {
            Object doctorIdObj = appointment.get("doctorId");
            if (doctorIdObj != null) {
                Map<String, Object> doctor = doctorClient.getDoctorById(Long.valueOf(doctorIdObj.toString()));
                if (doctor != null && doctor.get("consultationFee") != null) {
                    invoice.setConsultationFee(new BigDecimal(doctor.get("consultationFee").toString()));
                }
            }
        }

        invoice.calculateTotal();
        invoice.setPaymentStatus("PENDING");
        return repository.save(invoice);
    }

    @Transactional(readOnly = true)
    public List<Invoice> getAll() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public List<Invoice> byPatient(Long patientId) { return repository.findByPatientId(patientId); }

    @Transactional
    public Invoice markPaid(Long id) {
        Invoice inv = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Invoice not found: " + id));
        inv.setPaymentStatus("PAID");
        return repository.save(inv);
    }
}
