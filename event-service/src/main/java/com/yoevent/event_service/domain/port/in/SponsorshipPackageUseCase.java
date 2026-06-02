package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage;
import com.yoevent.event_service.infrastructure.web.mapper.SponsorshipPackageMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SponsorshipPackageRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): SponsorshipPackageUseCase.
 * Implemented by the application service SponsorshipPackageService.
 */
public interface SponsorshipPackageUseCase {

    List<SponsorshipPackageResponse> findAll();
    SponsorshipPackageResponse findById(UUID id);
    SponsorshipPackageResponse save(SponsorshipPackageRequest request);
    SponsorshipPackageResponse update(UUID id, SponsorshipPackageRequest request);
    void deleteById(UUID id);
}
