package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.AssignmentUseCase;
import com.yoevent.event_service.domain.port.out.AssignmentRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.entity.EventSchedule;
import com.yoevent.event_service.infrastructure.persistence.entity.Session;
import com.yoevent.event_service.infrastructure.persistence.entity.EventParticipant;
import com.yoevent.event_service.infrastructure.persistence.repository.EventParticipantRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.EventScheduleRepository;
import com.yoevent.event_service.infrastructure.persistence.repository.SessionRepository;
import com.yoevent.event_service.infrastructure.persistence.mapper.AssignmentEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.AssignmentRequest;
import com.yoevent.event_service.infrastructure.web.dto.AssignmentResponse;
import com.yoevent.event_service.infrastructure.web.mapper.AssignmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("eventAssignmentService")
@RequiredArgsConstructor
public class AssignmentService implements AssignmentUseCase {

    private final AssignmentRepositoryPort repository;
    private final EventParticipantRepository participantRepository;
    private final SessionRepository sessionRepository;
    private final EventScheduleRepository scheduleRepository;

    @Override
    public List<AssignmentResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> AssignmentMapper.toDto(AssignmentEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<AssignmentResponse> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream()
                .map(d -> AssignmentMapper.toDto(AssignmentEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<AssignmentResponse> findBySessionId(UUID sessionId) {
        return repository.findBySessionId(sessionId).stream()
                .map(d -> AssignmentMapper.toDto(AssignmentEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<AssignmentResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> AssignmentMapper.toDto(AssignmentEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public AssignmentResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> AssignmentMapper.toDto(AssignmentEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));
    }

    @Override
    public AssignmentResponse save(AssignmentRequest request) {
        validateAssignment(request);
        var domain = AssignmentEntityMapper.toDomain(AssignmentMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        return AssignmentMapper.toDto(AssignmentEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public AssignmentResponse update(UUID id, AssignmentRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));
        validateAssignment(request);
        var domain = AssignmentEntityMapper.toDomain(AssignmentMapper.toEntity(request));
        domain.setId(id);
        domain.setTenantId(existing.getTenantId());
        return AssignmentMapper.toDto(AssignmentEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Assignment not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private void validateAssignment(AssignmentRequest request) {
        if (request.getShiftStart() != null && request.getShiftEnd() != null) {
            if (request.getShiftStart().isAfter(request.getShiftEnd())) {
                throw new IllegalArgumentException("Shift start time must be before shift end time");
            }

            EventParticipant participant = participantRepository.findById(request.getEventParticipantId())
                    .orElseThrow(() -> new ResourceNotFoundException("EventParticipant not found with id: " + request.getEventParticipantId()));
            UUID eventId = participant.getEvent().getEventId();

            List<EventSchedule> schedules = scheduleRepository.findByEvent_EventId(eventId);
            if (!schedules.isEmpty()) {
                LocalDateTime eventMin = schedules.stream()
                        .map(EventSchedule::getStartDatetime)
                        .min(LocalDateTime::compareTo)
                        .orElse(LocalDateTime.MIN);
                LocalDateTime eventMax = schedules.stream()
                        .map(EventSchedule::getEndDatetime)
                        .max(LocalDateTime::compareTo)
                        .orElse(LocalDateTime.MAX);

                if (request.getShiftStart().isBefore(eventMin) || request.getShiftEnd().isAfter(eventMax)) {
                    throw new IllegalArgumentException(String.format(
                            "Assignment times must fall within the event boundaries: %s to %s", eventMin, eventMax));
                }
            }

            if (request.getSessionId() != null) {
                Session session = sessionRepository.findById(request.getSessionId())
                        .orElseThrow(() -> new ResourceNotFoundException("Session not found with id: " + request.getSessionId()));
                if (session.getStartTime() != null && session.getEndTime() != null) {
                    if (request.getShiftStart().isBefore(session.getStartTime()) || request.getShiftEnd().isAfter(session.getEndTime())) {
                        throw new IllegalArgumentException(String.format(
                                "Assignment times must fall within the session boundaries: %s to %s", session.getStartTime(), session.getEndTime()));
                    }
                }
            }
        }
    }
}
