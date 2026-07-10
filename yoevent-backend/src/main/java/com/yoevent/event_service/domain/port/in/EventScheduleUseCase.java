package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventScheduleRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventScheduleResponse;
import java.util.List;
import java.util.UUID;

public interface EventScheduleUseCase {
    List<EventScheduleResponse> findAll();
    EventScheduleResponse findById(UUID id);
    EventScheduleResponse save(EventScheduleRequest request);
    EventScheduleResponse update(UUID id, EventScheduleRequest request);
    void deleteById(UUID id);
    List<EventScheduleResponse> findByLocationId(UUID locationId);
}
