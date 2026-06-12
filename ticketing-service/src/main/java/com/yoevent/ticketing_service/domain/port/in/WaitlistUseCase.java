package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.domain.model.WaitlistEntry;
import java.util.List;
import java.util.UUID;

public interface WaitlistUseCase {
    WaitlistEntry join(WaitlistEntry entry);
    List<WaitlistEntry> findByEventId(UUID eventId);
    List<WaitlistEntry> findByUserId(UUID userId);
    WaitlistEntry findById(UUID id);
    WaitlistEntry notify(UUID id);
    WaitlistEntry convert(UUID id);
    void remove(UUID id);
    List<WaitlistEntry> findByLocationId(UUID locationId);
}
