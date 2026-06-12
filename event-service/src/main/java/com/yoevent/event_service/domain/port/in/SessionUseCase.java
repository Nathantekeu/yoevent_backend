package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import java.util.List;
import java.util.UUID;

public interface SessionUseCase {
    List<SessionResponse> findAll();
    SessionResponse findById(UUID id);
    SessionResponse save(SessionRequest request);
    SessionResponse update(UUID id, SessionRequest request);
    void deleteById(UUID id);
    List<SessionResponse> findByLocationId(UUID locationId);
}
