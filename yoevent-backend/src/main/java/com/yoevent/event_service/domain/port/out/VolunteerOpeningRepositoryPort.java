package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.VolunteerOpening;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VolunteerOpeningRepositoryPort {
    Optional<VolunteerOpening> findById(UUID id);
    List<VolunteerOpening> findAll();
    VolunteerOpening save(VolunteerOpening entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
    List<VolunteerOpening> findByEventId(UUID eventId);
}
