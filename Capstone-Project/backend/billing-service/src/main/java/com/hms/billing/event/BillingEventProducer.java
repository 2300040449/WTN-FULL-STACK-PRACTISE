package com.hms.billing.event;

import com.hms.billing.model.Invoice;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BillingEventProducer {

    public static final String TOPIC = "billing-events";
    public static final String EVENT_INVOICE_GENERATED = "INVOICE_GENERATED";

    private final KafkaTemplate<String, BillingEvent> kafkaTemplate;

    public BillingEventProducer(KafkaTemplate<String, BillingEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public BillingEvent publishInvoiceGenerated(Invoice invoice, String correlationId) {
        BillingEvent event = new BillingEvent(
                UUID.randomUUID().toString(),
                EVENT_INVOICE_GENERATED,
                Instant.now(),
                "billing-service",
                correlationId != null ? correlationId : UUID.randomUUID().toString(),
                "1.0",
                Map.of(
                        "invoiceId", invoice.getInvoiceId(),
                        "appointmentId", invoice.getAppointmentId(),
                        "patientId", invoice.getPatientId(),
                        "totalAmount", invoice.getTotalAmount().toPlainString(),
                        "paymentStatus", invoice.getPaymentStatus()));
        kafkaTemplate.send(TOPIC, String.valueOf(invoice.getInvoiceId()), event);
        return event;
    }
}
