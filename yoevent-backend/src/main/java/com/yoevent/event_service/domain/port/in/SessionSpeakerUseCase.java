package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionSpeakerResponse;
import java.util.List;
import java.util.UUID;

public interface SessionSpeakerUseCase {
    List<SessionSpeakerResponse> findAll();
    SessionSpeakerResponse findById(UUID id);
    SessionSpeakerResponse save(SessionSpeakerRequest request);
    SessionSpeakerResponse update(UUID id, SessionSpeakerRequest request);
    void deleteById(UUID id);
}
