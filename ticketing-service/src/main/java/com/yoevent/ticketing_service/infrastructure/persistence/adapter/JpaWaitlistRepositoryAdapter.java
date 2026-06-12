package com.yoevent.ticketing_service.infrastructure.persistence.adapter;

import com.yoevent.ticketing_service.domain.model.WaitlistEntry;
import com.yoevent.ticketing_service.domain.port.out.WaitlistRepositoryPort;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.WaitlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaWaitlistRepositoryAdapter implements WaitlistRepositoryPort {

    private final WaitlistRepository repository;

    @Override
    public Optional<WaitlistEntry> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<WaitlistEntry> findByEventId(UUID eventId) {
        return repository.findByEventIdOrderByPositionAsc(eventId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<WaitlistEntry> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public WaitlistEntry save(WaitlistEntry entry) {
        return toDomain(repository.save(toEntity(entry)));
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
    public long countByEventIdAndStatus(UUID eventId, String status) {
        return repository.countByEventIdAndStatus(eventId, status);
    }

    private WaitlistEntry toDomain(com.yoevent.ticketing_service.infrastructure.persistence.entity.WaitlistEntry e) {
        return WaitlistEntry.builder()
                .waitlistId(e.getWaitlistId())
                .tenantId(e.getTenantId())
                .eventId(e.getEventId())
                .ticketTypeId(e.getTicketTypeId())
                .userId(e.getUserId())
                .email(e.getEmail())
                .name(e.getName())
                .position(e.getPosition())
                .status(e.getStatus())
                .addedAt(e.getAddedAt())
                .notifiedAt(e.getNotifiedAt())
                .locationId(e.getLocationId())
                .build();
    }

    private com.yoevent.ticketing_service.infrastructure.persistence.entity.WaitlistEntry toEntity(WaitlistEntry d) {
        return com.yoevent.ticketing_service.infrastructure.persistence.entity.WaitlistEntry.builder()
                .waitlistId(d.getWaitlistId())
                .tenantId(d.getTenantId())
                .eventId(d.getEventId())
                .ticketTypeId(d.getTicketTypeId())
                .userId(d.getUserId())
                .email(d.getEmail())
                .name(d.getName())
                .position(d.getPosition())
                .status(d.getStatus())
                .addedAt(d.getAddedAt())
                .notifiedAt(d.getNotifiedAt())
                .locationId(d.getLocationId())
                .build();
    }

    @Override
    public List<WaitlistEntry> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream().map(this::toDomain).collect(Collectors.toList());
    }
}
