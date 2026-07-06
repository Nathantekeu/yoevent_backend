package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.CertificateUseCase;
import com.yoevent.event_service.domain.port.out.CertificateRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.CertificateEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.CertificateRequest;
import com.yoevent.event_service.infrastructure.web.dto.CertificateResponse;
import com.yoevent.event_service.infrastructure.web.mapper.CertificateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CertificateService implements CertificateUseCase {

    private final CertificateRepositoryPort repository;

    @Override
    public List<CertificateResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> CertificateMapper.toDto(CertificateEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<CertificateResponse> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream()
                .map(d -> CertificateMapper.toDto(CertificateEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<CertificateResponse> findByAttendeeId(UUID attendeeId) {
        return repository.findByAttendeeId(attendeeId).stream()
                .map(d -> CertificateMapper.toDto(CertificateEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public CertificateResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> CertificateMapper.toDto(CertificateEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found with id: " + id));
    }

    @Override
    @Transactional
    public CertificateResponse issue(CertificateRequest request) {
        var domain = CertificateEntityMapper.toDomain(CertificateMapper.toEntity(request));
        if (domain.getIssuedAt() == null) {
            domain.setIssuedAt(LocalDateTime.now());
        }
        if (domain.getCertificateCode() == null) {
            domain.setCertificateCode("CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (domain.getStatus() == null) {
            domain.setStatus("ISSUED");
        }
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        var saved = repository.save(domain);
        return CertificateMapper.toDto(CertificateEntityMapper.toEntity(saved));
    }

    @Override
    @Transactional
    public CertificateResponse update(UUID id, CertificateRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found with id: " + id));
        var domain = CertificateEntityMapper.toDomain(CertificateMapper.toEntity(request));
        domain.setCertificateId(id);
        domain.setTenantId(existing.getTenantId());
        return CertificateMapper.toDto(CertificateEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    @Transactional
    public void revoke(UUID id) {
        var cert = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found with id: " + id));
        cert.setStatus("REVOKED");
        repository.save(cert);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Certificate not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
