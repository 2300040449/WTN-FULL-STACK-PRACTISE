package com.hms.notification.repository;

import com.hms.notification.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByEventId(String eventId);
    List<Notification> findByRecipientUserIdOrderByCreatedAtDesc(Long userId);
    long countByRecipientUserIdAndReadStatusFalse(Long userId);
}
