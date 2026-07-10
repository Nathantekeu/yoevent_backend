package com.yoevent.event_service.domain.model.enums;

public enum EventStatus {
    DRAFT,
    PUBLISHED,
    CANCELLED,
    COMPLETED;

    public static EventStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return EventStatus.valueOf(value.trim().toUpperCase());
    }
}
