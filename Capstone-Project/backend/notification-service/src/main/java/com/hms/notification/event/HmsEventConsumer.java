package com.hms.notification.event;

import com.hms.notification.model.Notification;
import com.hms.notification.service.NotificationService;
import java.util.Map;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class HmsEventConsumer {

    private final NotificationService notificationService;

    public HmsEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = {"patient-events", "appointment-events", "billing-events"},
            groupId = "notification-service-group")
    public Notification onEvent(HmsEvent event) {
        if (event == null || event.eventId() == null || event.payload() == null) {
            return null;
        }
        Map<String, Object> payload = event.payload();
        Object recipient = payload.get("patientId");
        if (recipient == null) {
            return null;
        }

        Notification notification = new Notification();
        notification.setEventId(event.eventId());
        notification.setRecipientUserId(Long.valueOf(recipient.toString()));
        notification.setNotificationType(event.eventType());
        notification.setTitle(titleFor(event.eventType()));
        notification.setMessage(messageFor(event.eventType(), payload));
        return notificationService.createIfNotDuplicate(notification);
    }

    private String titleFor(String eventType) {
        return switch (eventType) {
            case "PATIENT_REGISTERED" -> "Welcome to HMS";
            case "APPOINTMENT_BOOKED" -> "Appointment Booked";
            case "APPOINTMENT_CONFIRMED" -> "Appointment Confirmed";
            case "APPOINTMENT_RESCHEDULED" -> "Appointment Rescheduled";
            case "APPOINTMENT_CANCELLED" -> "Appointment Cancelled";
            case "APPOINTMENT_COMPLETED" -> "Appointment Completed";
            case "INVOICE_GENERATED" -> "Invoice Generated";
            default -> "Hospital Notification";
        };
    }

    private String messageFor(String eventType, Map<String, Object> payload) {
        return switch (eventType) {
            case "PATIENT_REGISTERED" -> "Welcome " + payload.getOrDefault("firstName", "Patient")
                    + "! Your patient record is active.";
            case "INVOICE_GENERATED" -> "Invoice #" + payload.getOrDefault("invoiceId", "")
                    + " generated for amount " + payload.getOrDefault("totalAmount", "");
            default -> "Appointment #" + payload.getOrDefault("appointmentId", "")
                    + " update: " + eventType;
        };
    }
}
