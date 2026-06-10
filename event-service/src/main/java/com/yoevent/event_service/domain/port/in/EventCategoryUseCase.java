package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventCategoryRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventCategoryResponse;
import java.util.List;
import java.util.UUID;

public interface EventCategoryUseCase {
    List<EventCategoryResponse> findAll();
    EventCategoryResponse findById(UUID id);
    EventCategoryResponse save(EventCategoryRequest request);
    EventCategoryResponse update(UUID id, EventCategoryRequest request);
    void deleteById(UUID id);
}
