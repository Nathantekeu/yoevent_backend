package com.yoevent.notification_service.domain.port.in;

import com.yoevent.notification_service.infrastructure.web.dto.AuditLogRequest;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogResponse;
import com.yoevent.notification_service.infrastructure.persistence.entity.AuditLog;
import com.yoevent.notification_service.infrastructure.web.mapper.AuditLogMapper;
import com.yoevent.notification_service.infrastructure.persistence.repository.AuditLogRepository;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): AuditLogUseCase.
 * Implemented by the application service AuditLogService.
 */
public interface AuditLogUseCase {

    List<AuditLogResponse> findAll();
    AuditLogResponse findById(UUID id);
    AuditLogResponse save(AuditLogRequest request);
    AuditLogResponse update(UUID id, AuditLogRequest request);
    void deleteById(UUID id);
}
