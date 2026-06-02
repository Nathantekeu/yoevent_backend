package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.Platform;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlatformRepositoryPort {
    Optional<Platform> findById(UUID id);
    boolean existsById(UUID id);
    Platform save(Platform platform);
    void deleteById(UUID id);
    List<Platform> findAll();
}
