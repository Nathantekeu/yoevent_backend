package com.yoevent.event_service.domain.model.enums;

public enum SponsorStatus {
    PENDING,
    APPROVED,
    REJECTED;

    public static SponsorStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return SponsorStatus.valueOf(value.trim().toUpperCase());
    }
}
