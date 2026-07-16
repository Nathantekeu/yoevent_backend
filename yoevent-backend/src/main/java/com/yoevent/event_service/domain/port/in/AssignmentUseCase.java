package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.AssignmentRequest;
import com.yoevent.event_service.infrastructure.web.dto.AssignmentResponse;
import java.util.List;
import java.util.UUID;

public interface AssignmentUseCase {
    List<AssignmentResponse> findAll();
    List<AssignmentResponse> findByEventId(UUID eventId);
    List<AssignmentResponse> findBySessionId(UUID sessionId);
    List<AssignmentResponse> findByLocationId(UUID locationId);
    AssignmentResponse findById(UUID id);
    AssignmentResponse save(AssignmentRequest request);
    AssignmentResponse update(UUID id, AssignmentRequest request);
    void deleteById(UUID id);
}
