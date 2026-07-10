package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Certificate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CertificateRepositoryPort {
    Optional<Certificate> findById(UUID id);
    List<Certificate> findAll();
    List<Certificate> findByEventId(UUID eventId);
    List<Certificate> findByAttendeeId(UUID attendeeId);
    Certificate save(Certificate entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
