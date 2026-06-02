package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventCategoryRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventCategoryResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.EventCategory;
import com.yoevent.event_service.infrastructure.web.mapper.EventCategoryMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventCategoryRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): EventCategoryUseCase.
 * Implemented by the application service EventCategoryService.
 */
public interface EventCategoryUseCase {

    List<EventCategoryResponse> findAll();
    EventCategoryResponse findById(UUID id);
    EventCategoryResponse save(EventCategoryRequest request);
    EventCategoryResponse update(UUID id, EventCategoryRequest request);
    void deleteById(UUID id);
}
