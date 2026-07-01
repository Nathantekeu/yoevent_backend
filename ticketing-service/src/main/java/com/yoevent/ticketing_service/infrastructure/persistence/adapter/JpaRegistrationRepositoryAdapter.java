package com.yoevent.ticketing_service.infrastructure.persistence.adapter;

import com.yoevent.ticketing_service.domain.model.Registration;
import com.yoevent.ticketing_service.domain.model.TicketType;
import com.yoevent.ticketing_service.domain.port.out.RegistrationRepositoryPort;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaRegistrationRepositoryAdapter implements RegistrationRepositoryPort {

    private final RegistrationRepository repository;

    @Override
    public Optional<Registration> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Registration> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Registration save(Registration registration) {
        return toDomain(repository.save(toEntity(registration)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public long countByEventId(UUID eventId) {
        return repository.countByEventId(eventId);
    }

    @Override
    public List<Registration> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Registration> findByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Registration> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public boolean existsByUserIdAndEventId(UUID userId, UUID eventId) {
        return repository.existsByUserIdAndEventId(userId, eventId);
    }

    private Registration toDomain(com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration e) {
        TicketType ticketType = null;
        if (e.getTicketType() != null) {
            ticketType = TicketType.builder()
                    .ticketId(e.getTicketType().getTicketId())
                    .name(e.getTicketType().getName())
                    .price(e.getTicketType().getPrice())
                    .quantitySold(e.getTicketType().getQuantitySold())
                    .build();
        }
        return Registration.builder()
                .registrationId(e.getRegistrationId())
                .tenantId(e.getTenantId())
                .eventId(e.getEventId())
                .userId(e.getUserId())
                .ticketType(ticketType)
                .status(e.getStatus())
                .registeredAt(e.getRegisteredAt())
                .confirmationCode(e.getConfirmationCode())
                .checkedIn(e.getCheckedIn())
                .checkedInAt(e.getCheckedInAt())
                .qrCode(e.getQrCode())
                .locationId(e.getLocationId())
                .build();
    }

    private com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration toEntity(Registration d) {
        com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType ticketType = null;
        if (d.getTicketType() != null && d.getTicketType().getTicketId() != null) {
            ticketType = new com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType();
            ticketType.setTicketId(d.getTicketType().getTicketId());
            if (d.getTicketType().getName() != null) {
                ticketType.setName(d.getTicketType().getName());
            }
            if (d.getTicketType().getPrice() != null) {
                ticketType.setPrice(d.getTicketType().getPrice());
            }
            if (d.getTicketType().getQuantitySold() != null) {
                ticketType.setQuantitySold(d.getTicketType().getQuantitySold());
            }
        }
        return com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration.builder()
                .registrationId(d.getRegistrationId())
                .tenantId(d.getTenantId())
                .eventId(d.getEventId())
                .userId(d.getUserId())
                .ticketType(ticketType)
                .status(d.getStatus())
                .registeredAt(d.getRegisteredAt())
                .confirmationCode(d.getConfirmationCode())
                .checkedIn(d.getCheckedIn())
                .checkedInAt(d.getCheckedInAt())
                .qrCode(d.getQrCode())
                .locationId(d.getLocationId())
                .build();
    }

    @Override
    public List<Registration> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream().map(this::toDomain).collect(Collectors.toList());
    }
}
