package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Session;
import com.yoevent.event_service.infrastructure.web.mapper.SessionMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): SessionUseCase.
 * Implemented by the application service SessionService.
 */
public interface SessionUseCase {

    List<SessionResponse> findAll();
    SessionResponse findById(UUID id);
    SessionResponse save(SessionRequest request);
    SessionResponse update(UUID id, SessionRequest request);
    void deleteById(UUID id);
}
