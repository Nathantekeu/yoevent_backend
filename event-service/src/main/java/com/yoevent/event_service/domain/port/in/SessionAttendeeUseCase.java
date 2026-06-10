package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeResponse;
import java.util.List;
import java.util.UUID;

public interface SessionAttendeeUseCase {
    List<SessionAttendeeResponse> findAll();
    SessionAttendeeResponse findById(UUID id);
    SessionAttendeeResponse save(SessionAttendeeRequest request);
    SessionAttendeeResponse update(UUID id, SessionAttendeeRequest request);
    void deleteById(UUID id);
}
