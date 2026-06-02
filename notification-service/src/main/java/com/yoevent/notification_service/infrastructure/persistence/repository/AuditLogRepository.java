package com.yoevent.notification_service.infrastructure.persistence.repository;

import com.yoevent.notification_service.infrastructure.persistence.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
}