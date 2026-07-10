package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SessionRequest;
import com.yoevent.event_service.infrastructure.web.dto.SessionResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SessionUseCase {
    List<SessionResponse> findAll();
    Page<SessionResponse> findAll(Pageable pageable);
    SessionResponse findById(UUID id);
    SessionResponse save(SessionRequest request);
    SessionResponse update(UUID id, SessionRequest request);
    void deleteById(UUID id);
    List<SessionResponse> findByLocationId(UUID locationId);
}
