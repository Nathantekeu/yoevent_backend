package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SessionSpeaker;
import com.yoevent.event_service.infrastructure.web.mapper.SessionSpeakerMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionSpeakerRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): SessionSpeakerUseCase.
 * Implemented by the application service SessionSpeakerService.
 */
public interface SessionSpeakerUseCase {

    List<SessionSpeakerResponse> findAll();
    SessionSpeakerResponse findById(UUID id);
    SessionSpeakerResponse save(SessionSpeakerRequest request);
    SessionSpeakerResponse update(UUID id, SessionSpeakerRequest request);
    void deleteById(UUID id);
}
