package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.Platform;
import com.yoevent.auth_service.domain.port.in.PlatformUseCase;
import com.yoevent.auth_service.domain.port.out.PlatformRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PlatformService implements PlatformUseCase {

    private final PlatformRepositoryPort repository;

    @Override
    public List<Platform> findAll() {
        return repository.findAll();
    }

    @Override
    public Platform findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Platform not found with id: " + id));
    }

    @Override
    public Platform save(Platform platform) {
        return repository.save(platform);
    }

    @Override
    public Platform update(UUID id, Platform platform) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Platform not found with id: " + id));
        platform.setUuid(id);
        return repository.save(platform);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Platform not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
