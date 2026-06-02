package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventLocationRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventLocationResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventLocation;
import com.yoevent.event_service.infrastructure.web.mapper.EventLocationMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventLocationRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EventLocationUseCase.
 * Implemented by the application service EventLocationService.
 */
public interface EventLocationUseCase {

    List<EventLocationResponse> findAll();
    EventLocationResponse findById(UUID id);
    EventLocationResponse save(EventLocationRequest request);
    EventLocationResponse update(UUID id, EventLocationRequest request);
    void deleteById(UUID id);
}
