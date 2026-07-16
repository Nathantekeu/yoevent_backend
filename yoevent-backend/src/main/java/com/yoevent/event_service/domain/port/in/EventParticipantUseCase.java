package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.EventParticipantRequest;
import com.yoevent.event_service.infrastructure.web.dto.EventParticipantResponse;
import java.util.List;
import java.util.UUID;

public interface EventParticipantUseCase {
    List<EventParticipantResponse> findAll();
    List<EventParticipantResponse> findByEventId(UUID eventId);
    List<EventParticipantResponse> findByEventIdAndRoleName(UUID eventId, String roleName);
    EventParticipantResponse findById(UUID id);
    EventParticipantResponse save(EventParticipantRequest request);
    EventParticipantResponse update(UUID id, EventParticipantRequest request);
    void deleteById(UUID id);
}
