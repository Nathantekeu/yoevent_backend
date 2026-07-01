package com.yoevent.event_service.domain.port.out;

import java.util.UUID;

public interface TicketingServicePort {
    boolean isUserRegistered(UUID userId, UUID eventId);
}
