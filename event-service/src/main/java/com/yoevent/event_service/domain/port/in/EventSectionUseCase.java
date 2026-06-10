package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventSectionRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSectionResponse;

import java.util.List;
import java.util.UUID;

/**
 * Input port (use case): EventSectionUseCase.
 * Implemented by the application service EventSectionService.
 */
public interface EventSectionUseCase {

    List<EventSectionResponse> findAll();

    List<EventSectionResponse> findByEventId(UUID eventId);

    EventSectionResponse findById(UUID id);

    EventSectionResponse save(EventSectionRequest request);

    EventSectionResponse update(UUID id, EventSectionRequest request);

    void deleteById(UUID id);
}
