package com.hms.patient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import com.hms.patient.event.PatientEvent;
import com.hms.patient.event.PatientEventProducer;
import com.hms.patient.model.Patient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class PatientEventProducerTest {
    @Mock private KafkaTemplate<String, PatientEvent> kafkaTemplate;

    @Test
    void shouldPublishPatientRegisteredEvent() {
        Patient p = new Patient();
        p.setPatientId(1L);
        p.setPatientCode("PAT-12345678");
        p.setFirstName("Aarav");
        p.setLastName("Sharma");

        PatientEventProducer producer = new PatientEventProducer(kafkaTemplate);
        PatientEvent event = producer.publishPatientRegistered(p, "corr-1");

        assertEquals("PATIENT_REGISTERED", event.eventType());
        assertEquals("patient-service", event.sourceService());
        assertEquals("corr-1", event.correlationId());
        verify(kafkaTemplate).send(eq(PatientEventProducer.TOPIC), eq("1"), eq(event));
    }
}
