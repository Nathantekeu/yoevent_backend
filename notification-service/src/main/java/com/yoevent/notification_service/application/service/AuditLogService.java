package com.yoevent.notification_service.application.service;

import com.yoevent.notification_service.infrastructure.web.dto.AuditLogRequest;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.AuditLog;
import com.yoevent.notification_service.infrastructure.web.mapper.AuditLogMapper;
import com.yoevent.notification_service.infrastructure.persistence.repository.AuditLogRepository;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository repository;

    public List<AuditLogResponse> findAll() {
        return repository.findAll().stream()
                .map(AuditLogMapper::toDto)
                .collect(Collectors.toList());
    }

    public AuditLogResponse findById(UUID id) {
        AuditLog entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AuditLog not found with id: " + id));
        return AuditLogMapper.toDto(entity);
    }

    public AuditLogResponse save(AuditLogRequest request) {
        AuditLog entity = AuditLogMapper.toEntity(request);
        AuditLog saved_entity = repository.save(entity);
        return AuditLogMapper.toDto(saved_entity);
    }

    public AuditLogResponse update(UUID id, AuditLogRequest request) {
        AuditLog existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AuditLog not found with id: " + id));
        
        AuditLog updated_entity = AuditLogMapper.toEntity(request);
        updated_entity.setLogId(id);
        // keep old created_at etc.
        
        return AuditLogMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("AuditLog not found with id: " + id);
        }
        repository.deleteById(id);
    }
}