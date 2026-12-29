package com.hms.notification.service;

import com.hms.notification.model.Notification;
import com.hms.notification.repository.NotificationRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Notification createIfNotDuplicate(Notification notification) {
        if (repository.existsByEventId(notification.getEventId())) {
            return null;
        }
        return repository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> forUser(Long userId) {
        return repository.findByRecipientUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return repository.countByRecipientUserIdAndReadStatusFalse(userId);
    }

    @Transactional
    public Notification markRead(Long id, Long userId) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Notification not found: " + id));
        if (!n.getRecipientUserId().equals(userId)) {
            throw new SecurityException("Not authorized to modify this notification");
        }
        n.setReadStatus(true);
        return repository.save(n);
    }
}
