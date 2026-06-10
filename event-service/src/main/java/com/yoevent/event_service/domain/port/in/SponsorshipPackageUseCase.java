package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageResponse;
import java.util.List;
import java.util.UUID;

public interface SponsorshipPackageUseCase {
    List<SponsorshipPackageResponse> findAll();
    SponsorshipPackageResponse findById(UUID id);
    SponsorshipPackageResponse save(SponsorshipPackageRequest request);
    SponsorshipPackageResponse update(UUID id, SponsorshipPackageRequest request);
    void deleteById(UUID id);
}
