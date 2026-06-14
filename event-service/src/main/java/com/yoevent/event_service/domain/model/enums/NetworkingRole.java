package com.yoevent.event_service.domain.model.enums;

public enum NetworkingRole {
    VOLUNTEER,
    SPEAKER,
    STAFF;

    public static NetworkingRole fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return NetworkingRole.valueOf(value.trim().toUpperCase());
    }
}
