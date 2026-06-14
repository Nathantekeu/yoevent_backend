package com.yoevent.event_service.domain.exception;

/**
 * Thrown when a user attempts to vote/respond more than once on the same poll.
 */
public class DuplicateVoteException extends RuntimeException {
    public DuplicateVoteException(String message) {
        super(message);
    }
}
