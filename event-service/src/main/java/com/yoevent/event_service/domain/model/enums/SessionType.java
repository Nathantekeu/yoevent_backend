package com.yoevent.event_service.domain.model.enums;

public enum SessionType {
    KEYNOTE,
    WORKSHOP,
    PANEL,
    BREAK,
    NETWORKING;

    public static SessionType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return SessionType.valueOf(value.trim().toUpperCase());
    }
}
