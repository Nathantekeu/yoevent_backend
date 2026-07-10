package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.PollRequest;
import com.yoevent.event_service.infrastructure.web.dto.PollResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PollUseCase {
    List<PollResponse> findAll();
    Page<PollResponse> findAll(Pageable pageable);
    PollResponse findById(UUID id);
    PollResponse save(PollRequest request);
    PollResponse update(UUID id, PollRequest request);
    void deleteById(UUID id);
}
