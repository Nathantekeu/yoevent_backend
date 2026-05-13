package com.yoevent.notification_service.service;

import com.yoevent.notification_service.dto.AuditLogRequest;
import com.yoevent.notification_service.dto.AuditLogResponse;
import com.yoevent.notification_service.entity.AuditLog;
import com.yoevent.notification_service.mapper.AuditLogMapper;
import com.yoevent.notification_service.repository.AuditLogRepository;
import com.yoevent.notification_service.exception.ResourceNotFoundException;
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
        AuditLog savedEntity = repository.save(entity);
        return AuditLogMapper.toDto(savedEntity);
    }

    public AuditLogResponse update(UUID id, AuditLogRequest request) {
        AuditLog existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AuditLog not found with id: " + id));
        
        AuditLog updatedEntity = AuditLogMapper.toEntity(request);
        updatedEntity.setLogId(id);
        // keep old created_at etc.
        
        return AuditLogMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("AuditLog not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
