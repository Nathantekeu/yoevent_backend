package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.NetworkingRequest;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NetworkingUseCase {
    List<NetworkingResponse> findAll();
    Page<NetworkingResponse> findAll(Pageable pageable);
    NetworkingResponse findById(UUID id);
    NetworkingResponse save(NetworkingRequest request);
    NetworkingResponse update(UUID id, NetworkingRequest request);
    void deleteById(UUID id);
}
