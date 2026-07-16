package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Role;
import com.yoevent.event_service.domain.port.out.RoleRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.RoleEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component("eventJpaRoleRepositoryAdapter")
@RequiredArgsConstructor
public class JpaRoleRepositoryAdapter implements RoleRepositoryPort {

    private final EventRoleRepository repository;

    @Override
    public Optional<Role> findById(UUID id) {
        return repository.findById(id).map(RoleEntityMapper::toDomain);
    }

    @Override
    public List<Role> findAll() {
        return repository.findAll().stream().map(RoleEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Role> findByTenantId(UUID tenantId) {
        return repository.findByTenantIdOrTenantIdIsNull(tenantId).stream().map(RoleEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Role save(Role entity) {
        return RoleEntityMapper.toDomain(repository.save(RoleEntityMapper.toEntity(entity)));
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
