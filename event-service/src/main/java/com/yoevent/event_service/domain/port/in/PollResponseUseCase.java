package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import com.yoevent.event_service.infrastructure.persistence.repository.PollResponseRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Input port (use case): PollResponseUseCase.
 * Implemented by the application service PollResponseService.
 */
public interface PollResponseUseCase {

    List<PollResponse> findAll();
    Optional<PollResponse> findById(UUID id);
    PollResponse save(PollResponse poll_response);
    void deleteById(UUID id);
}
