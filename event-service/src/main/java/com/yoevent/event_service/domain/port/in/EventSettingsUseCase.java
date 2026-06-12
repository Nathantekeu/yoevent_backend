package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventSettingsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSettingsResponse;
import java.util.List;
import java.util.UUID;

public interface EventSettingsUseCase {
    List<EventSettingsResponse> findAll();

    EventSettingsResponse findById(UUID id);

    EventSettingsResponse findByEventId(UUID eventId);

    EventSettingsResponse save(EventSettingsRequest request);

    EventSettingsResponse update(UUID id, EventSettingsRequest request);

    void deleteById(UUID id);
}
