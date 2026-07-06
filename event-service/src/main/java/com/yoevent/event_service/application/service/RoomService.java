package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.RoomUseCase;
import com.yoevent.event_service.domain.port.out.RoomRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.RoomEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.RoomRequest;
import com.yoevent.event_service.infrastructure.web.dto.RoomResponse;
import com.yoevent.event_service.infrastructure.web.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService implements RoomUseCase {

    private final RoomRepositoryPort repository;

    @Override
    public List<RoomResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> RoomMapper.toDto(RoomEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomResponse> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream()
                .map(d -> RoomMapper.toDto(RoomEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> RoomMapper.toDto(RoomEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public RoomResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> RoomMapper.toDto(RoomEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }

    @Override
    public RoomResponse save(RoomRequest request) {
        if (request.getStatus() == null) {
            request.setStatus("AVAILABLE");
        }
        var domain = RoomEntityMapper.toDomain(RoomMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        return RoomMapper.toDto(RoomEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public RoomResponse update(UUID id, RoomRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        var domain = RoomEntityMapper.toDomain(RoomMapper.toEntity(request));
        domain.setRoomId(id);
        domain.setTenantId(existing.getTenantId());
        return RoomMapper.toDto(RoomEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Room not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
