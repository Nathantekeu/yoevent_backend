package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.NetworkingRequest;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Networking;
import com.yoevent.event_service.infrastructure.web.mapper.NetworkingMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.NetworkingRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): NetworkingUseCase.
 * Implemented by the application service NetworkingService.
 */
public interface NetworkingUseCase {

    List<NetworkingResponse> findAll();
    NetworkingResponse findById(UUID id);
    NetworkingResponse save(NetworkingRequest request);
    NetworkingResponse update(UUID id, NetworkingRequest request);
    void deleteById(UUID id);
}
