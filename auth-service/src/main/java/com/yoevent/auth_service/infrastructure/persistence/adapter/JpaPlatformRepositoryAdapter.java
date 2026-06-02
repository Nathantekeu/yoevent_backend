package com.yoevent.auth_service.infrastructure.persistence.adapter;

import com.yoevent.auth_service.domain.model.Platform;
import com.yoevent.auth_service.domain.port.out.PlatformRepositoryPort;
import com.yoevent.auth_service.infrastructure.persistence.repository.PlatformRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaPlatformRepositoryAdapter implements PlatformRepositoryPort {

    private final PlatformRepository repository;

    @Override
    public Optional<Platform> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public Platform save(Platform platform) {
        return toDomain(repository.save(toEntity(platform)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<Platform> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private Platform toDomain(com.yoevent.auth_service.infrastructure.persistence.entity.Platform e) {
        return Platform.builder()
                .uuid(e.getUuid())
                .tenantId(e.getTenantId())
                .name(e.getName())
                .version(e.getVersion())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private com.yoevent.auth_service.infrastructure.persistence.entity.Platform toEntity(Platform d) {
        return com.yoevent.auth_service.infrastructure.persistence.entity.Platform.builder()
                .uuid(d.getUuid())
                .tenantId(d.getTenantId())
                .name(d.getName())
                .version(d.getVersion())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
