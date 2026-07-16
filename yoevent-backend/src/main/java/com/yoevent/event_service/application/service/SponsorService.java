package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.event_service.domain.port.in.SponsorUseCase;
import com.yoevent.event_service.domain.port.out.SponsorRepositoryPort;
import com.yoevent.event_service.domain.port.out.EventRepositoryPort;
import com.yoevent.event_service.domain.port.out.EventScheduleRepositoryPort;
import com.yoevent.event_service.domain.port.out.SponsorshipPackageRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.BadRequestException;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.SponsorEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.SponsorRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorResponse;
import com.yoevent.event_service.infrastructure.web.mapper.SponsorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SponsorService implements SponsorUseCase {

    private final SponsorRepositoryPort repository;
    private final EventRepositoryPort eventRepository;
    private final EventScheduleRepositoryPort eventScheduleRepository;
    private final SponsorshipPackageRepositoryPort sponsorshipPackageRepository;
    private final com.yoevent.event_service.domain.port.out.OrganizationRepositoryPort organizationRepository;

    @Override
    public List<SponsorResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> SponsorMapper.toDto(SponsorEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<SponsorResponse> findAll(Pageable pageable) {
        return com.yoevent.event_service.application.util.PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public SponsorResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> SponsorMapper.toDto(SponsorEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
    }

    @Override
    public SponsorResponse save(SponsorRequest request) {
        var event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + request.getEventId()));

        // Check if the event is already over
        List<com.yoevent.event_service.domain.model.EventSchedule> schedules = eventScheduleRepository.findByEventId(request.getEventId());
        boolean isOver = !schedules.isEmpty() && schedules.stream()
                .allMatch(s -> s.getEndDatetime() != null && s.getEndDatetime().isBefore(LocalDateTime.now()));
        if (isOver) {
            throw new BadRequestException("The event has ended. Sponsorship applications are closed.");
        }

        // Check if package application window is closed
        if (request.getPackageId() != null) {
            var pkg = sponsorshipPackageRepository.findById(request.getPackageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sponsorship package not found with id: " + request.getPackageId()));
            if (pkg.getApplicationEnd() != null && pkg.getApplicationEnd().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Sponsorship application period has ended for this package.");
            }
            if (pkg.getApplicationStart() != null && pkg.getApplicationStart().isAfter(LocalDateTime.now())) {
                throw new BadRequestException("Sponsorship application period has not started yet for this package.");
            }
        }

        var domain = SponsorEntityMapper.toDomain(SponsorMapper.toEntity(request));
        domain.setTenantId(event.getTenantId());

        if (request.getOrganizationId() == null) {
            String orgName = request.getCompanyName() != null ? request.getCompanyName() : request.getName();
            if (orgName != null && !orgName.isBlank()) {
                var org = com.yoevent.event_service.domain.model.Organization.builder()
                        .tenantId(event.getTenantId())
                        .name(orgName)
                        .website(request.getWebsite())
                        .logo(request.getLogoUrl() != null ? request.getLogoUrl() : request.getLogo())
                        .type("sponsor")
                        .build();
                var savedOrg = organizationRepository.save(org);
                domain.setOrganization(savedOrg);
            }
        }

        var saved = repository.save(domain);
        return SponsorMapper.toDto(SponsorEntityMapper.toEntity(saved));
    }

    @Override
    public SponsorResponse update(UUID id, SponsorRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = SponsorEntityMapper.toDomain(SponsorMapper.toEntity(request));
        domain.setSponsorId(id);
        domain.setTenantId(existing.getTenantId());
        return SponsorMapper.toDto(SponsorEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
