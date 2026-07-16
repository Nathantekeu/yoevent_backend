package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.domain.model.WaitlistEntry;
import com.yoevent.ticketing_service.domain.port.in.WaitlistUseCase;
import com.yoevent.ticketing_service.domain.port.out.WaitlistRepositoryPort;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WaitlistService implements WaitlistUseCase {

    private final WaitlistRepositoryPort repository;

    @Override
    public WaitlistEntry join(WaitlistEntry entry) {
        long position = repository.countByEventIdAndStatus(entry.getEventId(), "WAITING") + 1;
        entry.setPosition((int) position);
        entry.setStatus("WAITING");
        entry.setAddedAt(LocalDateTime.now());
        if (entry.getTenantId() == null) {
            String contextTenantId = TenantContext.getTenantId();
            if (contextTenantId != null && !contextTenantId.isBlank()) {
                entry.setTenantId(UUID.fromString(contextTenantId));
            }
        }
        return repository.save(entry);
    }

    @Override
    public List<WaitlistEntry> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId);
    }

    @Override
    public List<WaitlistEntry> findByUserId(UUID userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public WaitlistEntry findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Waitlist entry not found: " + id));
    }

    @Override
    public WaitlistEntry notify(UUID id) {
        WaitlistEntry entry = findById(id);
        entry.setStatus("NOTIFIED");
        entry.setNotifiedAt(LocalDateTime.now());
        return repository.save(entry);
    }

    @Override
    public WaitlistEntry convert(UUID id) {
        WaitlistEntry entry = findById(id);
        entry.setStatus("CONVERTED");
        return repository.save(entry);
    }

    @Override
    public void remove(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Waitlist entry not found: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<WaitlistEntry> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId);
    }
}
