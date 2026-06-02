package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.TrackRequest;
import com.yoevent.event_service.infrastructure.web.dto.TrackResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Track;
import com.yoevent.event_service.infrastructure.web.mapper.TrackMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.TrackRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): TrackUseCase.
 * Implemented by the application service TrackService.
 */
public interface TrackUseCase {

    List<TrackResponse> findAll();
    TrackResponse findById(UUID id);
    TrackResponse save(TrackRequest request);
    TrackResponse update(UUID id, TrackRequest request);
    void deleteById(UUID id);
}
