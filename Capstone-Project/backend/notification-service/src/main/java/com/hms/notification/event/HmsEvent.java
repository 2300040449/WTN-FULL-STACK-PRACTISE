package com.hms.notification.event;

import java.time.Instant;
import java.util.Map;

public record HmsEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        String sourceService,
        String correlationId,
        String schemaVersion,
        Map<String, Object> payload) {}
