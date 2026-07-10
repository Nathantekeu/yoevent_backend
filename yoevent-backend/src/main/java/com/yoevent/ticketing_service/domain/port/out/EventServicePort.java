package com.yoevent.ticketing_service.domain.port.out;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface EventServicePort {

    Optional<LocalDateTime> getEventEndDate(UUID eventId);

    Optional<Boolean> isApprovalRequired(UUID eventId);
}
