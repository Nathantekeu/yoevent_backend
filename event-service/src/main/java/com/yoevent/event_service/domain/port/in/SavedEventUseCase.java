package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SavedEventRequest;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventResponse;
import java.util.List;
import java.util.UUID;

public interface SavedEventUseCase {
    List<SavedEventResponse> findByUserId(UUID userId);
    SavedEventResponse save(SavedEventRequest request);
    void deleteById(UUID id);
    void deleteByUserIdAndEventId(UUID userId, UUID eventId);
}
