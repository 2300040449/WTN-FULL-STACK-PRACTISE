package com.hms.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hms.notification.event.HmsEvent;
import com.hms.notification.event.HmsEventConsumer;
import com.hms.notification.model.Notification;
import com.hms.notification.service.NotificationService;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HmsEventConsumerTest {
    @Mock private NotificationService notificationService;

    @Test
    void shouldCreateWelcomeNotificationFromPatientRegisteredEvent() {
        HmsEventConsumer consumer = new HmsEventConsumer(notificationService);
        HmsEvent event = new HmsEvent(
                "evt-100",
                "PATIENT_REGISTERED",
                Instant.now(),
                "patient-service",
                "corr-100",
                "1.0",
                Map.of("patientId", 10L, "firstName", "Priya"));

        when(notificationService.createIfNotDuplicate(any(Notification.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Notification saved = consumer.onEvent(event);
        assertNotNull(saved);
        assertEquals("Welcome to HMS", saved.getTitle());
        assertEquals(10L, saved.getRecipientUserId());
        assertEquals("evt-100", saved.getEventId());
        verify(notificationService).createIfNotDuplicate(any(Notification.class));
    }
}
