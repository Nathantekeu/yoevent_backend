package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventScheduleRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventScheduleResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule;
import com.yoevent.event_service.infrastructure.web.mapper.EventScheduleMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventScheduleRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EventScheduleUseCase.
 * Implemented by the application service EventScheduleService.
 */
public interface EventScheduleUseCase {

    List<EventScheduleResponse> findAll();
    EventScheduleResponse findById(UUID id);
    EventScheduleResponse save(EventScheduleRequest request);
    EventScheduleResponse update(UUID id, EventScheduleRequest request);
    void deleteById(UUID id);
}
