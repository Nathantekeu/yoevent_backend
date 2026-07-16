package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Organization;
import com.yoevent.event_service.domain.port.out.OrganizationRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.OrganizationEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component("eventJpaOrganizationRepositoryAdapter")
@RequiredArgsConstructor
public class JpaOrganizationRepositoryAdapter implements OrganizationRepositoryPort {

    private final OrganizationRepository repository;

    @Override
    public Optional<Organization> findById(UUID id) {
        return repository.findById(id).map(OrganizationEntityMapper::toDomain);
    }

    @Override
    public List<Organization> findAll() {
        return repository.findAll().stream().map(OrganizationEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Organization save(Organization entity) {
        return OrganizationEntityMapper.toDomain(repository.save(OrganizationEntityMapper.toEntity(entity)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }
}
