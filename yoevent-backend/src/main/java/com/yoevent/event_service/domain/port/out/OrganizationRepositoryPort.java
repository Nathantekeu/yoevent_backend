package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Organization;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepositoryPort {
    Optional<Organization> findById(UUID id);
    List<Organization> findAll();
    Organization save(Organization entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
