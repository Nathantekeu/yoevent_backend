package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.WaitlistEntry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WaitlistRepositoryPort {
    Optional<WaitlistEntry> findById(UUID id);
    List<WaitlistEntry> findByEventId(UUID eventId);
    List<WaitlistEntry> findByUserId(UUID userId);
    WaitlistEntry save(WaitlistEntry entry);
    void deleteById(UUID id);
    boolean existsById(UUID id);
    long countByEventIdAndStatus(UUID eventId, String status);
    List<WaitlistEntry> findByLocationId(UUID locationId);
}
