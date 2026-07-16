package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.RoleRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoleResponse;
import java.util.List;
import java.util.UUID;

public interface RoleUseCase {
    List<RoleResponse> findAll();
    List<RoleResponse> findByTenantId(UUID tenantId);
    RoleResponse findById(UUID id);
    RoleResponse save(RoleRequest request);
    RoleResponse update(UUID id, RoleRequest request);
    void deleteById(UUID id);
}
