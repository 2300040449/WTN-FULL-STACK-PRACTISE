package com.hms.appointment.event;

import com.hms.appointment.model.Appointment;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AppointmentEventProducer {

    public static final String TOPIC = "appointment-events";

    private final KafkaTemplate<String, AppointmentEvent> kafkaTemplate;

    public AppointmentEventProducer(KafkaTemplate<String, AppointmentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public AppointmentEvent publishAppointmentEvent(String eventType, Appointment appointment, String correlationId) {
        AppointmentEvent event = new AppointmentEvent(
                UUID.randomUUID().toString(),
                eventType,
                Instant.now(),
                "appointment-service",
                correlationId != null ? correlationId : UUID.randomUUID().toString(),
                "1.0",
                Map.of(
                        "appointmentId", appointment.getAppointmentId(),
                        "patientId", appointment.getPatientId(),
                        "doctorId", appointment.getDoctorId(),
                        "appointmentDate", appointment.getAppointmentDate().toString(),
                        "status", appointment.getAppointmentStatus().name()));
        kafkaTemplate.send(TOPIC, String.valueOf(appointment.getAppointmentId()), event);
        return event;
    }
}
