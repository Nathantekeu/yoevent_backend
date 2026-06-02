package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.PollRequest;
import com.yoevent.event_service.infrastructure.web.dto.PollResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Poll;
import com.yoevent.event_service.infrastructure.web.mapper.PollMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.PollRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): PollUseCase.
 * Implemented by the application service PollService.
 */
public interface PollUseCase {

    List<PollResponse> findAll();
    PollResponse findById(UUID id);
    PollResponse save(PollRequest request);
    PollResponse update(UUID id, PollRequest request);
    void deleteById(UUID id);
}
