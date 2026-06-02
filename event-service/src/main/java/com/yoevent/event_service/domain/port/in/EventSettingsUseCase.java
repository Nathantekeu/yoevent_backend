package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventSettingsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventSettingsResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSettings;
import com.yoevent.event_service.infrastructure.web.mapper.EventSettingsMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventSettingsRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EventSettingsUseCase.
 * Implemented by the application service EventSettingsService.
 */
public interface EventSettingsUseCase {

    List<EventSettingsResponse> findAll();
    EventSettingsResponse findById(UUID id);
    EventSettingsResponse save(EventSettingsRequest request);
    EventSettingsResponse update(UUID id, EventSettingsRequest request);
    void deleteById(UUID id);
}
