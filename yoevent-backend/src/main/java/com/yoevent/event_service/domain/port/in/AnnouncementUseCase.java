package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.AnnouncementRequest;
import com.yoevent.event_service.infrastructure.web.dto.AnnouncementResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AnnouncementUseCase {
    List<AnnouncementResponse> findAll();
    Page<AnnouncementResponse> findAll(Pageable pageable);
    AnnouncementResponse findById(UUID id);
    AnnouncementResponse save(AnnouncementRequest request);
    AnnouncementResponse update(UUID id, AnnouncementRequest request);
    void deleteById(UUID id);
}
