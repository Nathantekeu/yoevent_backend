package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.OrganizationRequest;
import com.yoevent.event_service.infrastructure.web.dto.OrganizationResponse;
import java.util.List;
import java.util.UUID;

public interface OrganizationUseCase {
    List<OrganizationResponse> findAll();
    OrganizationResponse findById(UUID id);
    OrganizationResponse save(OrganizationRequest request);
    OrganizationResponse update(UUID id, OrganizationRequest request);
    void deleteById(UUID id);
}
