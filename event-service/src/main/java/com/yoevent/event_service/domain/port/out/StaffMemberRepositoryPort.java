package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.StaffMember;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StaffMemberRepositoryPort {
    Optional<StaffMember> findById(UUID id);
    List<StaffMember> findAll();
    List<StaffMember> findByEventId(UUID eventId);
    StaffMember save(StaffMember entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
    List<StaffMember> findByLocationId(UUID locationId);
}
