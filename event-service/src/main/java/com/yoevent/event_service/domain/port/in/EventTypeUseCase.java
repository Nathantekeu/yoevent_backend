package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventTypeRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventTypeResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventType;
import com.yoevent.event_service.infrastructure.web.mapper.EventTypeMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventTypeRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EventTypeUseCase.
 * Implemented by the application service EventTypeService.
 */
public interface EventTypeUseCase {

    List<EventTypeResponse> findAll();
    EventTypeResponse findById(UUID id);
    EventTypeResponse save(EventTypeRequest request);
    EventTypeResponse update(UUID id, EventTypeRequest request);
    void deleteById(UUID id);
}
