package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import com.yoevent.ticketing_service.infrastructure.web.mapper.RegistrationMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.RegistrationRepository;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.ticketing_service.infrastructure.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service managing user event ticket registrations with Redis-backed capacity checks.
 *
 * @author Thomas Djotio Ndié
 * @since 2026-05-27
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private static final int FREE_MAX_ATTENDEES  = 100;
    private static final int BASIC_MAX_ATTENDEES = 1000;

    private final RegistrationRepository repository;
    private final TicketCapacityService ticketCapacityService;
    private final TicketTypeRepository ticketTypeRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public List<RegistrationResponse> findAll() {
        return repository.findAll().stream()
                .map(RegistrationMapper::toDto)
                .collect(Collectors.toList());
    }

    public RegistrationResponse findById(UUID id) {
        Registration entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        return RegistrationMapper.toDto(entity);
    }

    public List<RegistrationResponse> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream()
                .map(RegistrationMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<RegistrationResponse> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream()
                .map(RegistrationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public RegistrationResponse save(RegistrationRequest request, String planTier) {
        UUID ticketTypeId = request.getTicketTypeId();
        if (ticketTypeId == null) {
            throw new BadRequestException("Ticket type ID is required");
        }

        UUID eventId = request.getEventId();
        if (eventId != null) {
            String tier = planTier != null ? planTier.toUpperCase() : "FREE";
            long current = repository.countByEventId(eventId);
            if ("FREE".equals(tier) && current >= FREE_MAX_ATTENDEES) {
                throw new BadRequestException(
                        "FREE plan is limited to " + FREE_MAX_ATTENDEES + " attendees per event. Upgrade to BASIC or PREMIUM.");
            } else if ("BASIC".equals(tier) && current >= BASIC_MAX_ATTENDEES) {
                throw new BadRequestException(
                        "BASIC plan is limited to " + BASIC_MAX_ATTENDEES + " attendees per event. Upgrade to PREMIUM.");
            }
        }

        // Reserve 1 capacity in Redis
        ticketCapacityService.reserveCapacity(ticketTypeId, 1);

        try {
            TicketType ticketType = ticketTypeRepository.findById(ticketTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + ticketTypeId));

            ticketType.setQuantitySold((ticketType.getQuantitySold() != null ? ticketType.getQuantitySold() : 0) + 1);
            ticketTypeRepository.save(ticketType);

            Registration entity = RegistrationMapper.toEntity(request);
            entity.setTicketType(ticketType);
            Registration saved_entity = repository.save(entity);

            // Notify attendee by email
            publishRegistrationConfirmed(saved_entity, ticketType);

            return RegistrationMapper.toDto(saved_entity);
        } catch (Exception e) {
            // Roll back Redis capacity reservation
            ticketCapacityService.releaseCapacity(ticketTypeId, 1);
            throw e;
        }
    }

    @Transactional
    public RegistrationResponse update(UUID id, RegistrationRequest request) {
        Registration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        
        Registration updated_entity = RegistrationMapper.toEntity(request);
        updated_entity.setRegistrationId(id);
        // Retain original ticket type mapping if not provided
        if (updated_entity.getTicketType() == null) {
            updated_entity.setTicketType(existing.getTicketType());
        }
        
        return RegistrationMapper.toDto(repository.save(updated_entity));
    }

    @Transactional
    public void deleteById(UUID id) {
        Registration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));

        TicketType ticketType = existing.getTicketType();
        if (ticketType != null) {
            int currentSold = ticketType.getQuantitySold() != null ? ticketType.getQuantitySold() : 0;
            ticketType.setQuantitySold(Math.max(0, currentSold - 1));
            ticketTypeRepository.save(ticketType);

            // Release 1 capacity back to Redis
            ticketCapacityService.releaseCapacity(ticketType.getTicketId(), 1);
        }

        repository.deleteById(id);
    }

    private void publishRegistrationConfirmed(Registration reg, TicketType ticketType) {
        try {
            String tenantId = reg.getTenantId() != null ? reg.getTenantId().toString() : "";
            String ticketName = ticketType.getName() != null ? ticketType.getName().replace("\"", "\\\"") : "Ticket";
            double price = ticketType.getPrice() != null ? ticketType.getPrice().doubleValue() : 0.0;
            String payload = String.format(
                "{\"registrationId\":\"%s\",\"userId\":\"%s\",\"tenantId\":\"%s\"," +
                "\"eventId\":\"%s\",\"ticketName\":\"%s\",\"price\":%.2f," +
                "\"confirmationCode\":\"%s\"}",
                reg.getRegistrationId(),
                reg.getUserId(),
                tenantId,
                reg.getEventId() != null ? reg.getEventId() : "",
                ticketName,
                price,
                reg.getConfirmationCode() != null ? reg.getConfirmationCode() : "");
            kafkaTemplate.send("registration-confirmed", reg.getRegistrationId().toString(), payload);
        } catch (Exception e) {
            log.warn("Failed to publish registration-confirmed event for {}: {}", reg.getRegistrationId(), e.getMessage());
        }
    }
}