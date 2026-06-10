package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.NetworkingRequest;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingResponse;
import java.util.List;
import java.util.UUID;

public interface NetworkingUseCase {
    List<NetworkingResponse> findAll();
    NetworkingResponse findById(UUID id);
    NetworkingResponse save(NetworkingRequest request);
    NetworkingResponse update(UUID id, NetworkingRequest request);
    void deleteById(UUID id);
}
