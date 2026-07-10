package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventResourceRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventResourceResponse;
import java.util.List;
import java.util.UUID;

public interface EventResourceUseCase {
    List<EventResourceResponse> findAll();
    List<EventResourceResponse> findByEventId(UUID eventId);
    EventResourceResponse findById(UUID id);
    EventResourceResponse save(EventResourceRequest request);
    EventResourceResponse update(UUID id, EventResourceRequest request);
    void deleteById(UUID id);
    List<EventResourceResponse> findByLocationId(UUID locationId);
}
