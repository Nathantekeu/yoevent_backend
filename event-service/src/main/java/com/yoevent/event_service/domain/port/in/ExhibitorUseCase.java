package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExhibitorUseCase {
    List<ExhibitorResponse> findAll();
    Page<ExhibitorResponse> findAll(Pageable pageable);
    ExhibitorResponse findById(UUID id);
    ExhibitorResponse save(ExhibitorRequest request);
    ExhibitorResponse update(UUID id, ExhibitorRequest request);
    void deleteById(UUID id);
    List<ExhibitorResponse> findByLocationId(UUID locationId);
}
