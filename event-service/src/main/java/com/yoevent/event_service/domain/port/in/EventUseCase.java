package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.web.mapper.EventMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EventUseCase.
 * Implemented by the application service EventService.
 */
public interface EventUseCase {

    List<EventResponse> findAll();
    List<EventResponse> findByTenantId(UUID tenantId);
    EventResponse findById(UUID id);
    EventResponse save(EventRequest request, String plan_tier);
    EventResponse update(UUID id, EventRequest request, String plan_tier);
    void deleteById(UUID id);
}
