package com.hms.patient.event;

import com.hms.patient.model.Patient;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PatientEventProducer {

    public static final String TOPIC = "patient-events";
    public static final String EVENT_PATIENT_REGISTERED = "PATIENT_REGISTERED";

    private final KafkaTemplate<String, PatientEvent> kafkaTemplate;

    public PatientEventProducer(KafkaTemplate<String, PatientEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public PatientEvent publishPatientRegistered(Patient patient, String correlationId) {
        PatientEvent event = new PatientEvent(
                UUID.randomUUID().toString(),
                EVENT_PATIENT_REGISTERED,
                Instant.now(),
                "patient-service",
                correlationId != null ? correlationId : UUID.randomUUID().toString(),
                "1.0",
                Map.of(
                        "patientId", patient.getPatientId(),
                        "patientCode", patient.getPatientCode(),
                        "firstName", patient.getFirstName(),
                        "lastName", patient.getLastName()));
        kafkaTemplate.send(TOPIC, String.valueOf(patient.getPatientId()), event);
        return event;
    }
}
