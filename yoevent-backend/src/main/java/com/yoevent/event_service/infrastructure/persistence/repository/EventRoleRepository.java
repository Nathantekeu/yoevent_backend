package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventRoleRepository extends JpaRepository<Role, UUID> {
    List<Role> findByTenantIdOrTenantIdIsNull(UUID tenantId);
}
