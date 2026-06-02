package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.AnnouncementRequest;
import com.yoevent.event_service.infrastructure.web.dto.AnnouncementResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Announcement;
import com.yoevent.event_service.infrastructure.web.mapper.AnnouncementMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.AnnouncementRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): AnnouncementUseCase.
 * Implemented by the application service AnnouncementService.
 */
public interface AnnouncementUseCase {

    List<AnnouncementResponse> findAll();
    AnnouncementResponse findById(UUID id);
    AnnouncementResponse save(AnnouncementRequest request);
    AnnouncementResponse update(UUID id, AnnouncementRequest request);
    void deleteById(UUID id);
}
