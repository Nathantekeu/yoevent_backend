package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant;
import com.yoevent.event_service.infrastructure.persistence.repository.EventParticipantRepository;
import com.yoevent.event_service.infrastructure.web.dto.StaffResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final EventParticipantRepository participantRepository;

    private static final UUID STAFF_ROLE_ID = UUID.fromString("a0000000-0000-0000-0000-000000000002");
    private static final UUID ADMIN_ROLE_ID = UUID.fromString("a0000000-0000-0000-0000-000000000003");

    public List<StaffResponse> findStaffByEvent(UUID eventId) {
        List<EventParticipant> list = participantRepository.findByEventEventId(eventId);
        return list.stream()
                .filter(p -> p.getRole() != null && (STAFF_ROLE_ID.equals(p.getRole().getId()) || ADMIN_ROLE_ID.equals(p.getRole().getId())))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<StaffResponse> findAllStaff() {
        List<EventParticipant> list = participantRepository.findAll();
        return list.stream()
                .filter(p -> p.getRole() != null && (STAFF_ROLE_ID.equals(p.getRole().getId()) || ADMIN_ROLE_ID.equals(p.getRole().getId())))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StaffResponse mapToResponse(EventParticipant p) {
        return StaffResponse.builder()
                .staffId(p.getId())
                .eventId(p.getEvent() != null ? p.getEvent().getEventId() : null)
                .tenantId(p.getTenantId())
                .name(p.getPerson() != null ? (p.getPerson().getFirstName() + " " + p.getPerson().getLastName()).trim() : "Unnamed Staff")
                .email(p.getPerson() != null ? p.getPerson().getEmail() : null)
                .roleName(p.getRole() != null ? p.getRole().getName() : "Staff")
                .build();
    }
}
