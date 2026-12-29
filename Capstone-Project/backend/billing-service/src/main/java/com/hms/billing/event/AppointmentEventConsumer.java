package com.hms.billing.event;

import com.hms.billing.model.Invoice;
import com.hms.billing.service.BillingService;
import java.util.Map;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AppointmentEventConsumer {

    private final BillingService billingService;
    private final BillingEventProducer billingEventProducer;

    public AppointmentEventConsumer(BillingService billingService, BillingEventProducer billingEventProducer) {
        this.billingService = billingService;
        this.billingEventProducer = billingEventProducer;
    }

    @KafkaListener(topics = "appointment-events", groupId = "billing-service-group")
    public void onAppointmentEvent(Map<String, Object> event) {
        if (event == null || !"APPOINTMENT_COMPLETED".equals(event.get("eventType"))) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> payload = (Map<String, Object>) event.get("payload");
        if (payload == null || payload.get("appointmentId") == null || payload.get("patientId") == null) {
            return;
        }

        Invoice invoice = new Invoice();
        invoice.setAppointmentId(Long.valueOf(payload.get("appointmentId").toString()));
        invoice.setPatientId(Long.valueOf(payload.get("patientId").toString()));
        try {
            Invoice saved = billingService.generate(invoice);
            billingEventProducer.publishInvoiceGenerated(saved, String.valueOf(event.get("correlationId")));
        } catch (IllegalStateException duplicateOrIneligible) {
            // Idempotent: duplicate invoice for the same appointment is safely ignored
        }
    }
}
