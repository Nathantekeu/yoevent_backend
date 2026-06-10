package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PollResponseUseCase {
    List<PollResponse> findAll();
    Optional<PollResponse> findById(UUID id);
    PollResponse save(PollResponse pollResponse);
    void deleteById(UUID id);
}
