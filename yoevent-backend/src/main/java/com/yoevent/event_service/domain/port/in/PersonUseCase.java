package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.PersonRequest;
import com.yoevent.event_service.infrastructure.web.dto.PersonResponse;
import java.util.List;
import java.util.UUID;

public interface PersonUseCase {
    List<PersonResponse> findAll();
    PersonResponse findById(UUID id);
    PersonResponse save(PersonRequest request);
    PersonResponse update(UUID id, PersonRequest request);
    void deleteById(UUID id);
}
