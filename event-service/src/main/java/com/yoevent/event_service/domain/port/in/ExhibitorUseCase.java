package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Exhibitor;
import com.yoevent.event_service.infrastructure.web.mapper.ExhibitorMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.ExhibitorRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): ExhibitorUseCase.
 * Implemented by the application service ExhibitorService.
 */
public interface ExhibitorUseCase {

    List<ExhibitorResponse> findAll();
    ExhibitorResponse findById(UUID id);
    ExhibitorResponse save(ExhibitorRequest request);
    ExhibitorResponse update(UUID id, ExhibitorRequest request);
    void deleteById(UUID id);
}
