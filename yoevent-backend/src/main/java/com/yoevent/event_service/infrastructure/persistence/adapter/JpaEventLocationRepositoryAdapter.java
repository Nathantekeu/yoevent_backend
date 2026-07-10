package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.EventLocation;
import com.yoevent.event_service.domain.port.out.EventLocationRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.EventLocationEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.EventLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaEventLocationRepositoryAdapter implements EventLocationRepositoryPort {

    private final EventLocationRepository repository;

    @Override
    public Optional<EventLocation> findById(UUID id) {
        return repository.findById(id).map(EventLocationEntityMapper::toDomain);
    }

    @Override
    public List<EventLocation> findAll() {
        return repository.findAll().stream().map(EventLocationEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public EventLocation save(EventLocation entity) {
        return EventLocationEntityMapper.toDomain(repository.save(EventLocationEntityMapper.toEntity(entity)));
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
    public List<EventLocation> findWithinRadius(double lat, double lon, double radiusMeters) {
        String tenantId = com.yoevent.common.tenant.TenantContext.getTenantId();
        return repository.findWithinRadius(lat, lon, radiusMeters, tenantId).stream()
                .map(EventLocationEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void syncGeoPoint(UUID locationId, double lat, double lon) {
        repository.syncGeoPoint(locationId, lat, lon);
    }
}
