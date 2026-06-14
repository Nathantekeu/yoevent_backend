package com.yoevent.event_service.application.validation;

import com.yoevent.event_service.application.exception.BadRequestException;
import com.yoevent.event_service.domain.model.enums.EventFormat;
import com.yoevent.event_service.domain.model.enums.EventStatus;
import com.yoevent.event_service.domain.model.enums.EventVisibility;

/**
 * Helper to validate raw String values (kept as VARCHAR in the DB) against the
 * domain enums. Throws {@link BadRequestException} when a non-null value does not
 * match a known enum constant.
 */
public final class EnumValidation {

    private EnumValidation() {
    }

    public static void validateEventStatus(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        try {
            EventStatus.fromString(value);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid event status: " + value
                    + ". Allowed: DRAFT, PUBLISHED, CANCELLED, COMPLETED");
        }
    }

    public static void validateEventVisibility(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        try {
            EventVisibility.fromString(value);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid event visibility: " + value
                    + ". Allowed: PUBLIC, PRIVATE, UNLISTED");
        }
    }

    public static void validateEventFormat(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        try {
            EventFormat.fromString(value);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid event format: " + value
                    + ". Allowed: IN_PERSON, VIRTUAL, HYBRID");
        }
    }
}
