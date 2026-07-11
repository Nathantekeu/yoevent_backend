package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.UserRole;
import com.yoevent.auth_service.domain.port.out.UserRoleRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.entity.Role;
import com.yoevent.auth_service.infrastructure.persistence.entity.User;
import com.yoevent.auth_service.infrastructure.persistence.repository.RoleRepository;
import com.yoevent.auth_service.infrastructure.persistence.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaUserRoleRepositoryAdapter implements UserRoleRepositoryPort {

    private final UserRoleRepository repository;
    private final RoleRepository roleRepository;

    @Override
    public Optional<UserRole> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<UserRole> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public UserRole save(UserRole userRole) {
        return toDomain(repository.save(toEntity(userRole)));
    }

    @Override
    public void delete(UserRole userRole) {
        repository.delete(toEntity(userRole));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<UserRole> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private UserRole toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.UserRole e) {
        return UserRole.builder()
                .id(e.getId())
                .userId(e.getUser() != null ? e.getUser().getUserId() : null)
                .roleId(e.getRole() != null ? e.getRole().getRoleId() : null)
                .roleName(e.getRole() != null ? e.getRole().getName() : null)
                .tenantId(e.getTenantId())
                .eventId(e.getEventId())
                .assignedAt(e.getAssignedAt())
                .assignedBy(e.getAssignedBy())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.UserRole toEntity(UserRole d) {
        User user = null;
        if (d.getUserId() != null) {
            user = new User();
            user.setUserId(d.getUserId());
        }
        // Use a Hibernate-managed reference (not a bare POJO stub) so that a subsequent
        // read within the same transaction/persistence-context resolves the real role
        // name from the DB instead of reusing this incomplete instance by identity.
        Role role = d.getRoleId() != null ? roleRepository.getReferenceById(d.getRoleId()) : null;
        return com.yoevent.auth_service.infrastructure.persistence.entity.UserRole.builder()
                .id(d.getId())
                .user(user)
                .role(role)
                .tenantId(d.getTenantId())
                .eventId(d.getEventId())
                .assignedAt(d.getAssignedAt())
                .assignedBy(d.getAssignedBy())
                .build();
    }
}
