package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.common.tenant.TenantGuard;
import com.yoevent.event_service.domain.port.in.ExhibitorUseCase;
import com.yoevent.event_service.infrastructure.exception.BadRequestException;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.entity.*;
import com.yoevent.event_service.infrastructure.persistence.repository.*;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExhibitorService implements ExhibitorUseCase {

    private final EventParticipantRepository participantRepository;
    private final AssignmentRepository assignmentRepository;
    private final PersonRepository personRepository;
    private final OrganizationRepository organizationRepository;
    private final EventRepository eventRepository;
    private final EventRoleRepository roleRepository;
    private final RoomRepository roomRepository;

    private static final UUID EXHIBITOR_ROLE_ID = UUID.fromString("a0000000-0000-0000-0000-000000000004");

    @Override
    public List<ExhibitorResponse> findAll() {
        // Query participants that have the Exhibitor role
        List<EventParticipant> participants = participantRepository.findAll().stream()
                .filter(p -> p.getRole() != null && EXHIBITOR_ROLE_ID.equals(p.getRole().getId()))
                .collect(Collectors.toList());

        return participants.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public Page<ExhibitorResponse> findAll(Pageable pageable) {
        return com.yoevent.event_service.application.util.PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public ExhibitorResponse findById(UUID id) {
        EventParticipant participant = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        if (participant.getRole() == null || !EXHIBITOR_ROLE_ID.equals(participant.getRole().getId())) {
            throw new ResourceNotFoundException("Participant is not an exhibitor");
        }
        return mapToResponse(participant);
    }

    @Override
    @Transactional
    public ExhibitorResponse save(ExhibitorRequest request) {
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + request.getEventId()));

        UUID tenantId = event.getTenantId();

        // 1. Create or Find Person
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";
        Person person = personRepository.findByEmail(email).orElse(null);
        if (person == null) {
            String fullName = request.getName() != null ? request.getName().trim() : "Exhibitor Contact";
            String firstName = fullName;
            String lastName = "";
            int spaceIdx = fullName.indexOf(' ');
            if (spaceIdx > 0) {
                firstName = fullName.substring(0, spaceIdx);
                lastName = fullName.substring(spaceIdx + 1);
            }
            person = Person.builder()
                    .tenantId(tenantId)
                    .firstName(firstName)
                    .lastName(lastName)
                    .email(email)
                    .phone("N/A")
                    .build();
            person = personRepository.save(person);
        }

        // 2. Create or Find Organization
        String orgName = request.getCompanyName() != null ? request.getCompanyName().trim() : "Exhibitor Company";
        Organization org = organizationRepository.findByNameAndTenantId(orgName, tenantId).orElse(null);
        if (org == null) {
            org = Organization.builder()
                    .tenantId(tenantId)
                    .name(orgName)
                    .website(request.getWebsite())
                    .logo(request.getLogoUrl() != null ? request.getLogoUrl() : request.getLogo())
                    .type("exhibitor")
                    .build();
            org = organizationRepository.save(org);
        }

        // Link person and organization
        person.setOrganization(org);
        personRepository.save(person);

        // 3. Create EventParticipant
        Role exhibitorRole = roleRepository.findById(EXHIBITOR_ROLE_ID)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor role not found"));

        EventParticipant participant = EventParticipant.builder()
                .tenantId(tenantId)
                .event(event)
                .person(person)
                .role(exhibitorRole)
                .status(request.getStatus() != null ? request.getStatus() : "PENDING")
                .build();
        participant = participantRepository.save(participant);

        // 4. Create Assignment (for booth details)
        Room room = null;
        if (request.getLocationId() != null) {
            room = roomRepository.findById(request.getLocationId()).orElse(null);
        }

        Assignment assignment = Assignment.builder()
                .tenantId(tenantId)
                .eventParticipant(participant)
                .location(room)
                .task(request.getBoothNumber() != null ? request.getBoothNumber() : "General Exhibition")
                .notes("Exhibitor Booth allocation")
                .build();
        assignmentRepository.save(assignment);

        return mapToResponse(participant);
    }

    @Override
    @Transactional
    public ExhibitorResponse update(UUID id, ExhibitorRequest request) {
        EventParticipant participant = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        TenantGuard.requireTenantAccess(participant.getTenantId());

        if (request.getStatus() != null) {
            participant.setStatus(request.getStatus());
        }
        participant = participantRepository.save(participant);

        // Update organization metadata if person belongs to one
        Person person = participant.getPerson();
        if (person != null) {
            if (request.getName() != null) {
                String fullName = request.getName().trim();
                int spaceIdx = fullName.indexOf(' ');
                if (spaceIdx > 0) {
                    person.setFirstName(fullName.substring(0, spaceIdx));
                    person.setLastName(fullName.substring(spaceIdx + 1));
                } else {
                    person.setFirstName(fullName);
                    person.setLastName("");
                }
            }
            if (request.getEmail() != null) {
                person.setEmail(request.getEmail());
            }
            personRepository.save(person);

            Organization org = person.getOrganization();
            if (org != null) {
                if (request.getCompanyName() != null) {
                    org.setName(request.getCompanyName());
                }
                if (request.getWebsite() != null) {
                    org.setWebsite(request.getWebsite());
                }
                if (request.getLogoUrl() != null) {
                    org.setLogo(request.getLogoUrl());
                }
                organizationRepository.save(org);
            }
        }

        // Update Assignment booth number
        List<Assignment> assignments = assignmentRepository.findByEventParticipantId(id);
        if (!assignments.isEmpty()) {
            Assignment assignment = assignments.get(0);
            if (request.getBoothNumber() != null) {
                assignment.setTask(request.getBoothNumber());
            }
            if (request.getLocationId() != null) {
                Room room = roomRepository.findById(request.getLocationId()).orElse(null);
                assignment.setLocation(room);
            }
            assignmentRepository.save(assignment);
        }

        return mapToResponse(participant);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        EventParticipant participant = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        TenantGuard.requireTenantAccess(participant.getTenantId());

        // Delete assignments first
        List<Assignment> assignments = assignmentRepository.findByEventParticipantId(id);
        assignmentRepository.deleteAll(assignments);

        participantRepository.delete(participant);
    }

    private ExhibitorResponse mapToResponse(EventParticipant p) {
        ExhibitorResponse res = new ExhibitorResponse();
        res.setExhibitorId(p.getId());
        res.setEventId(p.getEvent() != null ? p.getEvent().getEventId() : null);
        res.setStatus(p.getStatus());
        res.setTenantId(p.getTenantId());

        Person person = p.getPerson();
        if (person != null) {
            res.setName((person.getFirstName() + " " + person.getLastName()).trim());
            res.setEmail(person.getEmail());
            res.setUserId(person.getId()); // using person ID as userId reference

            Organization org = person.getOrganization();
            if (org != null) {
                res.setCompanyName(org.getName());
                res.setWebsite(org.getWebsite());
                res.setLogo(org.getLogo());
                res.setLogoUrl(org.getLogo());
            }
        }

        List<Assignment> assignments = assignmentRepository.findByEventParticipantId(p.getId());
        if (!assignments.isEmpty()) {
            Assignment a = assignments.get(0);
            res.setBoothNumber(a.getTask());
            res.setLocationId(a.getLocation() != null ? a.getLocation().getRoomId() : null);
        }

        return res;
    }
}
