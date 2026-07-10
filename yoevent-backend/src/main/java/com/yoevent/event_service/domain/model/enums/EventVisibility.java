package com.yoevent.event_service.domain.model.enums;

public enum EventVisibility {
    PUBLIC,
    PRIVATE,
    UNLISTED;

    public static EventVisibility fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return EventVisibility.valueOf(value.trim().toUpperCase());
    }
}
