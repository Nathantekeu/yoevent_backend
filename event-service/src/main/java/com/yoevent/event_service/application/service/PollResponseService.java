package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.exception.DuplicateVoteException;
import com.yoevent.event_service.domain.port.in.PollResponseUseCase;
import com.yoevent.event_service.domain.port.out.PollResponseRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import com.yoevent.event_service.infrastructure.persistence.mapper.PollResponseEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PollResponseService implements PollResponseUseCase {

    private final PollResponseRepositoryPort repository;
    private final com.yoevent.event_service.domain.port.out.PollRepositoryPort pollRepositoryPort;
    private final com.yoevent.event_service.domain.port.out.EventScheduleRepositoryPort eventScheduleRepositoryPort;
    private final com.yoevent.event_service.domain.port.out.TicketingServicePort ticketingServicePort;

    @Override
    public List<PollResponse> findAll() {
        return repository.findAll().stream()
                .map(PollResponseEntityMapper::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<PollResponse> findById(UUID id) {
        return repository.findById(id).map(PollResponseEntityMapper::toEntity);
    }

    @Override
    public PollResponse save(PollResponse pollResponse) {
        UUID pollId = pollResponse.getPoll() != null ? pollResponse.getPoll().getPollId() : null;
        UUID userId = pollResponse.getUserId();
        
        if (pollId != null) {
            com.yoevent.event_service.domain.model.Poll pollDomain = pollRepositoryPort.findById(pollId)
                .orElseThrow(() -> new com.yoevent.event_service.application.exception.ResourceNotFoundException("Poll not found with ID: " + pollId));
            
            if (pollDomain.getEvent() != null) {
                UUID eventId = pollDomain.getEvent().getEventId();
                
                // Check if the event is over
                List<com.yoevent.event_service.domain.model.EventSchedule> schedules = eventScheduleRepositoryPort.findByEventId(eventId);
                if (schedules != null) {
                    for (com.yoevent.event_service.domain.model.EventSchedule schedule : schedules) {
                        if (schedule.getEndDatetime() != null && java.time.LocalDateTime.now().isAfter(schedule.getEndDatetime())) {
                            throw new com.yoevent.event_service.application.exception.BadRequestException("Voting is closed — this event has ended.");
                        }
                    }
                }

                // Check if user is registered/has ticket
                if (userId == null || !ticketingServicePort.isUserRegistered(userId, eventId)) {
                    throw new com.yoevent.event_service.application.exception.BadRequestException("Only registered attendees who have bought a ticket can participate in polls.");
                }
            }
        }

        // Prevent a user from voting more than once on the same poll. A unique DB
        // constraint backs this check (uq_poll_response_user_poll) for race safety.
        if (pollId != null && userId != null && repository.existsByPollAndUser(pollId, userId)) {
            throw new DuplicateVoteException(
                    "User " + userId + " has already responded to poll " + pollId);
        }
        var domain = PollResponseEntityMapper.toDomain(pollResponse);
        if (TenantContext.getTenantId() != null) {
            domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        }
        return PollResponseEntityMapper.toEntity(repository.save(domain));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
