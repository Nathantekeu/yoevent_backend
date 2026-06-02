package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics;
import com.yoevent.event_service.infrastructure.web.mapper.EventAnalyticsMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventAnalyticsRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EventAnalyticsUseCase.
 * Implemented by the application service EventAnalyticsService.
 */
public interface EventAnalyticsUseCase {

    List<EventAnalyticsResponse> findAll();
    EventAnalyticsResponse findById(UUID id);
    EventAnalyticsResponse save(EventAnalyticsRequest request);
    EventAnalyticsResponse update(UUID id, EventAnalyticsRequest request);
    void deleteById(UUID id);
}
