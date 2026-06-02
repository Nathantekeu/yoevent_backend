package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.Platform;
import java.util.List;
import java.util.UUID;

public interface PlatformUseCase {
    List<Platform> findAll();
    Platform findById(UUID id);
    Platform save(Platform platform);
    Platform update(UUID id, Platform platform);
    void deleteById(UUID id);
}
