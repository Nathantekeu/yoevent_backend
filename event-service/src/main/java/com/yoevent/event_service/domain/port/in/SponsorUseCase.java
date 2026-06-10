package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SponsorRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorResponse;
import java.util.List;
import java.util.UUID;

public interface SponsorUseCase {
    List<SponsorResponse> findAll();
    SponsorResponse findById(UUID id);
    SponsorResponse save(SponsorRequest request);
    SponsorResponse update(UUID id, SponsorRequest request);
    void deleteById(UUID id);
}
