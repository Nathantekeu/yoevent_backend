package com.yoevent.event_service.domain.exception;

/**
 * Thrown when a caller attempts to access or mutate a resource that belongs to
 * a different tenant than the one in the current security context.
 */
public class TenantIsolationException extends RuntimeException {
    public TenantIsolationException(String message) {
        super(message);
    }
}
