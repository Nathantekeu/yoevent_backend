package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.SponsorRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Sponsor;
import com.yoevent.event_service.infrastructure.web.mapper.SponsorMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SponsorRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): SponsorUseCase.
 * Implemented by the application service SponsorService.
 */
public interface SponsorUseCase {

    List<SponsorResponse> findAll();
    SponsorResponse findById(UUID id);
    SponsorResponse save(SponsorRequest request);
    SponsorResponse update(UUID id, SponsorRequest request);
    void deleteById(UUID id);
}
