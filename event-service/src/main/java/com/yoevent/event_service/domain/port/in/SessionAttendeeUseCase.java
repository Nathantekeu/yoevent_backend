package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionAttendeeResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SessionAttendee;
import com.yoevent.event_service.infrastructure.web.mapper.SessionAttendeeMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionAttendeeRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): SessionAttendeeUseCase.
 * Implemented by the application service SessionAttendeeService.
 */
public interface SessionAttendeeUseCase {

    List<SessionAttendeeResponse> findAll();
    SessionAttendeeResponse findById(UUID id);
    SessionAttendeeResponse save(SessionAttendeeRequest request);
    SessionAttendeeResponse update(UUID id, SessionAttendeeRequest request);
    void deleteById(UUID id);
}
