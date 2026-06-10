package com.yoevent.notification_service.application.service;

import com.yoevent.notification_service.domain.model.AuditLog;
import com.yoevent.notification_service.domain.port.in.AuditLogUseCase;
import com.yoevent.notification_service.domain.port.out.AuditLogRepositoryPort;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogRequest;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogResponse;
import com.yoevent.notification_service.infrastructure.web.mapper.AuditLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditLogService implements AuditLogUseCase {

    private final AuditLogRepositoryPort repository;

    @Override
    public List<AuditLogResponse> findAll() {
        return repository.findAll().stream()
                .map(AuditLogMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public AuditLogResponse findById(UUID id) {
        AuditLog auditLog = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AuditLog not found with id: " + id));
        return AuditLogMapper.toDto(auditLog);
    }

    @Override
    public AuditLogResponse save(AuditLogRequest request) {
        AuditLog saved = repository.save(AuditLogMapper.toDomain(request));
        return AuditLogMapper.toDto(saved);
    }

    @Override
    public AuditLogResponse update(UUID id, AuditLogRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AuditLog not found with id: " + id));
        AuditLog updated = AuditLogMapper.toDomain(request);
        updated.setLogId(id);
        return AuditLogMapper.toDto(repository.save(updated));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("AuditLog not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
