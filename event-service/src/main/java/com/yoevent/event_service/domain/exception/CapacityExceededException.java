package com.yoevent.event_service.domain.exception;

/**
 * Thrown when an event has reached its maximum capacity and no more
 * registrations/tickets can be accepted.
 */
public class CapacityExceededException extends RuntimeException {
    public CapacityExceededException(String message) {
        super(message);
    }
}
