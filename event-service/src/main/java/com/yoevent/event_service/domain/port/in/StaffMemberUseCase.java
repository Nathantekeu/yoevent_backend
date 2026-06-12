package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.StaffMemberRequest;
import com.yoevent.event_service.infrastructure.web.dto.StaffMemberResponse;
import java.util.List;
import java.util.UUID;

public interface StaffMemberUseCase {
    List<StaffMemberResponse> findAll();
    List<StaffMemberResponse> findByEventId(UUID eventId);
    StaffMemberResponse findById(UUID id);
    StaffMemberResponse save(StaffMemberRequest request);
    StaffMemberResponse update(UUID id, StaffMemberRequest request);
    StaffMemberResponse checkIn(UUID id);
    void deleteById(UUID id);
    List<StaffMemberResponse> findByLocationId(UUID locationId);
}
