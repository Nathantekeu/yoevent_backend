package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SavedEventRequest;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Event;
import com.yoevent.event_service.infrastructure.persistence.entity.SavedEvent;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.web.mapper.SavedEventMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.SavedEventRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): SavedEventUseCase.
 * Implemented by the application service SavedEventService.
 */
public interface SavedEventUseCase {

    List<SavedEventResponse> findByUserId(UUID userId);
    SavedEventResponse save(SavedEventRequest request);
    void deleteById(UUID id);
    void deleteByUserIdAndEventId(UUID userId, UUID eventId);
}
