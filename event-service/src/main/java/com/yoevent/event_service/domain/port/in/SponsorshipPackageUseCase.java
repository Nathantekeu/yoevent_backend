package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SponsorshipPackageUseCase {
    List<SponsorshipPackageResponse> findAll();
    Page<SponsorshipPackageResponse> findAll(Pageable pageable);
    SponsorshipPackageResponse findById(UUID id);
    SponsorshipPackageResponse save(SponsorshipPackageRequest request);
    SponsorshipPackageResponse update(UUID id, SponsorshipPackageRequest request);
    void deleteById(UUID id);
}
