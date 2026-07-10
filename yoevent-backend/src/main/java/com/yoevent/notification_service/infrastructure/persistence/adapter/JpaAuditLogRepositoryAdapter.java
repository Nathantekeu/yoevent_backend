package com.yoevent.notification_service.infrastructure.persistence.adapter;

import com.yoevent.notification_service.domain.model.AuditLog;
import com.yoevent.notification_service.domain.port.out.AuditLogRepositoryPort;
import com.yoevent.notification_service.infrastructure.persistence.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaAuditLogRepositoryAdapter implements AuditLogRepositoryPort {

    private final AuditLogRepository repository;

    @Override
    public Optional<AuditLog> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<AuditLog> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public AuditLog save(AuditLog auditLog) {
        return toDomain(repository.save(toEntity(auditLog)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    private AuditLog toDomain(com.yoevent.notification_service.infrastructure.persistence.entity.AuditLog e) {
        return AuditLog.builder()
                .logId(e.getLogId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .action(e.getAction())
                .entityType(e.getEntityType())
                .entityId(e.getEntityId())
                .metadata(e.getMetadata())
                .timestamp(e.getTimestamp())
                .build();
    }

    private com.yoevent.notification_service.infrastructure.persistence.entity.AuditLog toEntity(AuditLog d) {
        return com.yoevent.notification_service.infrastructure.persistence.entity.AuditLog.builder()
                .logId(d.getLogId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .action(d.getAction())
                .entityType(d.getEntityType())
                .entityId(d.getEntityId())
                .metadata(d.getMetadata())
                .timestamp(d.getTimestamp())
                .build();
    }
}
