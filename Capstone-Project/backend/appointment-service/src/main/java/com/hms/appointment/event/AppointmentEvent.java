package com.hms.appointment.event;

import java.time.Instant;
import java.util.Map;

public record AppointmentEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        String sourceService,
        String correlationId,
        String schemaVersion,
        Map<String, Object> payload) {}
