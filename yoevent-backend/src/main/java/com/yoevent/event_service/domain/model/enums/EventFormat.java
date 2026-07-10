package com.yoevent.event_service.domain.model.enums;

public enum EventFormat {
    IN_PERSON,
    VIRTUAL,
    HYBRID;

    public static EventFormat fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return EventFormat.valueOf(value.trim().toUpperCase());
    }
}
