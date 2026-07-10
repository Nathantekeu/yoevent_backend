package com.yoevent.event_service.domain.exception;

/**
 * Thrown when an entity is moved into a state that is not a valid transition
 * from its current state (e.g. publishing a cancelled event).
 */
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
