package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningRequest;
import com.yoevent.event_service.infrastructure.web.dto.VolunteerOpeningResponse;
import java.util.List;
import java.util.UUID;

public interface VolunteerOpeningUseCase {
    List<VolunteerOpeningResponse> findAll();
    VolunteerOpeningResponse findById(UUID id);
    VolunteerOpeningResponse save(VolunteerOpeningRequest request);
    VolunteerOpeningResponse update(UUID id, VolunteerOpeningRequest request);
    void deleteById(UUID id);
}
