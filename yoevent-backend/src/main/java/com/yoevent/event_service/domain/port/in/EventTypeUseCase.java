package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventTypeRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventTypeResponse;
import java.util.List;
import java.util.UUID;

public interface EventTypeUseCase {
    List<EventTypeResponse> findAll();
    EventTypeResponse findById(UUID id);
    EventTypeResponse save(EventTypeRequest request);
    EventTypeResponse update(UUID id, EventTypeRequest request);
    void deleteById(UUID id);
}
