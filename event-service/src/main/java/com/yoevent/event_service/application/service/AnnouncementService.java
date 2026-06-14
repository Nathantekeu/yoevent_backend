package com.yoevent.event_service.application.service;

import com.yoevent.event_service.domain.port.in.AnnouncementUseCase;
import com.yoevent.event_service.domain.port.out.AnnouncementRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.AnnouncementEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.AnnouncementRequest;
import com.yoevent.event_service.infrastructure.web.dto.AnnouncementResponse;
import com.yoevent.event_service.infrastructure.web.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import com.yoevent.event_service.application.security.EventAuthorization;
import com.yoevent.event_service.domain.exception.TenantIsolationException;
import org.slf4j.MDC;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.application.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementService implements AnnouncementUseCase {

    private final AnnouncementRepositoryPort repository;

    @Override
    public List<AnnouncementResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> AnnouncementMapper.toDto(AnnouncementEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<AnnouncementResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public AnnouncementResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> AnnouncementMapper.toDto(AnnouncementEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));
    }

    @Override
    public AnnouncementResponse save(AnnouncementRequest request) {
        if (!EventAuthorization.hasManagementRole()) {
            throw new TenantIsolationException("Caller must hold TENANT_OWNER or ADMIN role to manage announcements");
        }
        MDC.put("tenantId", TenantContext.getTenantId() != null ? TenantContext.getTenantId() : "system");
        var domain = AnnouncementEntityMapper.toDomain(AnnouncementMapper.toEntity(request));
        var saved = repository.save(domain);
        return AnnouncementMapper.toDto(AnnouncementEntityMapper.toEntity(saved));
    }

    @Override
    public AnnouncementResponse update(UUID id, AnnouncementRequest request) {
        if (!EventAuthorization.hasManagementRole()) {
            throw new TenantIsolationException("Caller must hold TENANT_OWNER or ADMIN role to manage announcements");
        }
        MDC.put("tenantId", TenantContext.getTenantId() != null ? TenantContext.getTenantId() : "system");
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));
        var domain = AnnouncementEntityMapper.toDomain(AnnouncementMapper.toEntity(request));
        domain.setAnnouncementId(id);
        return AnnouncementMapper.toDto(AnnouncementEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Announcement not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
