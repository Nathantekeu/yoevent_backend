package com.yoevent.ticketing_service.application.service;

import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.ticketing_service.domain.model.Registration;
import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.domain.port.in.RegistrationUseCase;
import com.yoevent.ticketing_service.domain.port.out.AuthServicePort;
import com.yoevent.ticketing_service.domain.port.out.EventPublisherPort;
import com.yoevent.ticketing_service.domain.port.out.EventServicePort;
import com.yoevent.ticketing_service.domain.port.out.RegistrationRepositoryPort;
import com.yoevent.ticketing_service.domain.port.out.TicketTypeRepositoryPort;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.ticketing_service.infrastructure.exception.BadRequestException;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService implements RegistrationUseCase {

    private final RegistrationRepositoryPort repository;
    private final TicketCapacityService ticketCapacityService;
    private final TicketTypeRepositoryPort ticketTypeRepository;
    private final EventPublisherPort eventPublisher;
    private final EventServicePort eventServicePort;
    private final AuthServicePort authServicePort;

    @Override
    public List<Registration> findAll() {
        return repository.findAll();
    }

    @Override
    public Registration findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
    }

    @Override
    public List<Registration> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId);
    }

    @Override
    public List<Registration> findByUserId(UUID userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public List<Registration> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId);
    }

    @Override
    @Transactional
    public Registration save(Registration registration, String planTier) {
        UUID ticketTypeId = registration.getTicketType() != null
                ? registration.getTicketType().getTicketId()
                : null;
        if (ticketTypeId == null) {
            throw new BadRequestException("Ticket type ID is required");
        }

        if (registration.getTenantId() == null) {
            String contextTenantId = TenantContext.getTenantId();
            if (contextTenantId != null && !contextTenantId.isBlank()) {
                registration.setTenantId(UUID.fromString(contextTenantId));
            }
        }

        UUID eventId = registration.getEventId();
        boolean requiresApproval = false;
        if (eventId != null) {
            eventServicePort.getEventEndDate(eventId).ifPresent(endDate -> {
                if (endDate.isBefore(LocalDateTime.now())) {
                    throw new BadRequestException("Cannot purchase tickets for an event that has already ended");
                }
            });
            requiresApproval = eventServicePort.isApprovalRequired(eventId).orElse(false);

            UUID tenantId = registration.getTenantId();
            if (tenantId != null) {
                AuthServicePort.TenantLimits limits = authServicePort.getTenantLimits(tenantId);
                Integer maxAttendees = limits.maxAttendeesPerEvent();
                if (maxAttendees != null && maxAttendees >= 0) {
                    long current = repository.countByEventId(eventId);
                    if (current >= maxAttendees) {
                        throw new BadRequestException(
                                limits.planName() + " plan is limited to " + maxAttendees
                                        + " attendees per event. Upgrade to continue.");
                    }
                }
            }
        }

        if (requiresApproval) {
            registration.setStatus("PENDING_APPROVAL");
        } else if (registration.getStatus() == null) {
            registration.setStatus("CONFIRMED");
        }

        if (registration.getRegisteredAt() == null) {
            registration.setRegisteredAt(LocalDateTime.now());
        }

        ticketCapacityService.reserveCapacity(ticketTypeId, 1);

        try {
            TicketType ticketType = ticketTypeRepository.findById(ticketTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + ticketTypeId));

            ticketType.setQuantitySold((ticketType.getQuantitySold() != null ? ticketType.getQuantitySold() : 0) + 1);
            ticketTypeRepository.save(ticketType);

            registration.setTicketType(ticketType);
            Registration saved = repository.save(registration);
            if (!requiresApproval) {
                publishRegistrationConfirmed(saved, ticketType);
            }
            return saved;
        } catch (Exception e) {
            ticketCapacityService.releaseCapacity(ticketTypeId, 1);
            throw e;
        }
    }

    @Override
    @Transactional
    public Registration update(UUID id, Registration registration) {
        Registration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));

        registration.setRegistrationId(id);
        if (registration.getTicketType() == null) {
            registration.setTicketType(existing.getTicketType());
        }

        return repository.save(registration);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        Registration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));

        TicketType ticketType = existing.getTicketType();
        if (ticketType != null && ticketType.getTicketId() != null) {
            TicketType loaded = ticketTypeRepository.findById(ticketType.getTicketId())
                    .orElseThrow(() -> new ResourceNotFoundException("TicketType not found"));
            int currentSold = loaded.getQuantitySold() != null ? loaded.getQuantitySold() : 0;
            loaded.setQuantitySold(Math.max(0, currentSold - 1));
            ticketTypeRepository.save(loaded);
            ticketCapacityService.releaseCapacity(loaded.getTicketId(), 1);
        }

        repository.deleteById(id);
    }

    @Override
    @Transactional
    public Registration checkIn(UUID id) {
        Registration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        if (Boolean.TRUE.equals(existing.getCheckedIn())) {
            throw new BadRequestException("Registration already checked in");
        }
        existing.setCheckedIn(true);
        existing.setCheckedInAt(LocalDateTime.now());
        existing.setStatus("CHECKED_IN");
        return repository.save(existing);
    }

    @Override
    public List<Registration> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId);
    }

    @Override
    public boolean existsByUserIdAndEventId(UUID userId, UUID eventId) {
        return repository.existsByUserIdAndEventId(userId, eventId);
    }

    private void publishRegistrationConfirmed(Registration reg, TicketType ticketType) {
        eventPublisher.publishRegistrationConfirmed(RegistrationConfirmedEvent.builder()
                .registrationId(reg.getRegistrationId() != null ? reg.getRegistrationId().toString() : null)
                .userId(reg.getUserId() != null ? reg.getUserId().toString() : null)
                .tenantId(reg.getTenantId() != null ? reg.getTenantId().toString() : null)
                .eventId(reg.getEventId() != null ? reg.getEventId().toString() : null)
                .ticketName(ticketType.getName())
                .price(ticketType.getPrice() != null ? ticketType.getPrice().doubleValue() : 0.0)
                .confirmationCode(reg.getConfirmationCode())
                .build());
    }
}
