package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventAnalyticsResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventAnalyticsUseCase {
    List<EventAnalyticsResponse> findAll();
    Page<EventAnalyticsResponse> findAll(Pageable pageable);
    EventAnalyticsResponse findById(UUID id);
    EventAnalyticsResponse save(EventAnalyticsRequest request);
    EventAnalyticsResponse update(UUID id, EventAnalyticsRequest request);
    void deleteById(UUID id);
}
