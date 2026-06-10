package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Networking;
import com.yoevent.event_service.domain.port.out.NetworkingRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.NetworkingEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.NetworkingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaNetworkingRepositoryAdapter implements NetworkingRepositoryPort {

    private final NetworkingRepository repository;

    @Override
    public Optional<Networking> findById(UUID id) {
        return repository.findById(id).map(NetworkingEntityMapper::toDomain);
    }

    @Override
    public List<Networking> findAll() {
        return repository.findAll().stream().map(NetworkingEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Networking save(Networking entity) {
        return NetworkingEntityMapper.toDomain(repository.save(NetworkingEntityMapper.toEntity(entity)));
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
