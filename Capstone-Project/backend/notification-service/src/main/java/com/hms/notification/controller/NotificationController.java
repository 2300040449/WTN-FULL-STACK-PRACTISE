package com.hms.notification.controller;

import com.hms.notification.model.Notification;
import com.hms.notification.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping("/user/{userId}")
    public List<Notification> forUser(@PathVariable Long userId, HttpServletRequest request) {
        enforceSelfOrAdmin(userId, request);
        return service.forUser(userId);
    }

    @GetMapping("/user/{userId}/unread-count")
    public Map<String, Long> unreadCount(@PathVariable Long userId, HttpServletRequest request) {
        enforceSelfOrAdmin(userId, request);
        return Map.of("unreadCount", service.unreadCount(userId));
    }

    @PatchMapping("/{id}/read")
    public Notification markRead(@PathVariable Long id, HttpServletRequest request) {
        Long authUserId = (Long) request.getAttribute("hmsUserId");
        return service.markRead(id, authUserId);
    }

    private void enforceSelfOrAdmin(Long targetUserId, HttpServletRequest request) {
        Long authUserId = (Long) request.getAttribute("hmsUserId");
        String role = String.valueOf(request.getAttribute("hmsUserRole"));
        if (!"ADMIN".equals(role) && !targetUserId.equals(authUserId)) {
            throw new SecurityException("Forbidden: cannot access another user's notifications");
        }
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> notFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> forbidden(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", ex.getMessage()));
    }
}
