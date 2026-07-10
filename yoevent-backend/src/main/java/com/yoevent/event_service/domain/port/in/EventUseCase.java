package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.application.dto.EventRequest;
import com.yoevent.event_service.application.dto.EventResponse;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventUseCase {
    List<EventResponse> findAll();

    Page<EventResponse> findAll(Pageable pageable);

    List<EventResponse> findByTenantId(UUID tenantId);

    EventResponse findById(UUID id);

    EventResponse save(EventRequest request, String planTier);

    EventResponse update(UUID id, EventRequest request, String planTier);

    EventResponse cancelEvent(UUID id);

    EventResponse publishEvent(UUID id);

    EventResponse cloneEvent(UUID id);

    void deleteById(UUID id);

    String uploadCoverImage(UUID id, InputStream inputStream, String originalFilename);

    String uploadImage(InputStream inputStream, String originalFilename);
}
