package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SavedEventRequest;
import com.yoevent.event_service.infrastructure.web.dto.SavedEventResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SavedEventUseCase {
    List<SavedEventResponse> findByUserId(UUID userId);
    Page<SavedEventResponse> findByUserId(UUID userId, Pageable pageable);
    SavedEventResponse save(SavedEventRequest request);
    void deleteById(UUID id);
    void deleteByUserIdAndEventId(UUID userId, UUID eventId);
}
