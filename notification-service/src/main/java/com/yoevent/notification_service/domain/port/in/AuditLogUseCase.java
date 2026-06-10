package com.yoevent.notification_service.domain.port.in;

import com.yoevent.notification_service.infrastructure.web.dto.AuditLogRequest;
import com.yoevent.notification_service.infrastructure.web.dto.AuditLogResponse;

import java.util.List;
import java.util.UUID;

public interface AuditLogUseCase {

    List<AuditLogResponse> findAll();
    AuditLogResponse findById(UUID id);
    AuditLogResponse save(AuditLogRequest request);
    AuditLogResponse update(UUID id, AuditLogRequest request);
    void deleteById(UUID id);
}
