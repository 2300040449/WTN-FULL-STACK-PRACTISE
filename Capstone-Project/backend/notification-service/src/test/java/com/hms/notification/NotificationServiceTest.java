package com.hms.notification;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.hms.notification.model.Notification;
import com.hms.notification.repository.NotificationRepository;
import com.hms.notification.service.NotificationService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock private NotificationRepository repository;
    @InjectMocks private NotificationService service;

    @Test
    void shouldPreventDuplicateEventsAndEnforceOwnership() {
        Notification n = new Notification();
        n.setEventId("evt-1");
        n.setRecipientUserId(10L);

        when(repository.existsByEventId("evt-1")).thenReturn(false);
        when(repository.save(any(Notification.class))).thenReturn(n);
        assertNotNull(service.createIfNotDuplicate(n));

        when(repository.existsByEventId("evt-1")).thenReturn(true);
        assertNull(service.createIfNotDuplicate(n));

        when(repository.findById(1L)).thenReturn(Optional.of(n));
        assertThrows(SecurityException.class, () -> service.markRead(1L, 99L));
    }
}
