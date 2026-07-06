package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.NetworkingUseCase;
import com.yoevent.event_service.domain.port.out.NetworkingRepositoryPort;
import com.yoevent.event_service.domain.port.out.EventRepositoryPort;
import com.yoevent.event_service.domain.port.out.EventScheduleRepositoryPort;
import com.yoevent.event_service.domain.port.out.VolunteerOpeningRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.BadRequestException;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.NetworkingEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingRequest;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingResponse;
import com.yoevent.event_service.infrastructure.web.mapper.NetworkingMapper;
import lombok.RequiredArgsConstructor;
import com.yoevent.event_service.application.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NetworkingService implements NetworkingUseCase {

    private final NetworkingRepositoryPort repository;
    private final EventRepositoryPort eventRepository;
    private final EventScheduleRepositoryPort eventScheduleRepository;
    private final VolunteerOpeningRepositoryPort volunteerOpeningRepository;

    @Override
    public List<NetworkingResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<NetworkingResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public NetworkingResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
    }

    @Override
    public NetworkingResponse save(NetworkingRequest request) {
        var event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + request.getEventId()));

        if ("VOLUNTEER".equalsIgnoreCase(request.getRole())) {
            // Check if the event is already over
            List<com.yoevent.event_service.domain.model.EventSchedule> schedules = eventScheduleRepository.findByEventId(request.getEventId());
            boolean isOver = !schedules.isEmpty() && schedules.stream()
                    .allMatch(s -> s.getEndDatetime() != null && s.getEndDatetime().isBefore(LocalDateTime.now()));
            if (isOver) {
                throw new BadRequestException("The event has ended. Volunteer applications are closed.");
            }

            // Check if volunteer openings for the event are closed
            List<com.yoevent.event_service.domain.model.VolunteerOpening> openings = volunteerOpeningRepository.findByEventId(request.getEventId());
            if (!openings.isEmpty()) {
                boolean allClosed = openings.stream().allMatch(o -> o.getApplicationEnd() != null && o.getApplicationEnd().isBefore(LocalDateTime.now()));
                if (allClosed) {
                    throw new BadRequestException("Volunteer applications for this event are closed.");
                }
            }
        }

        var domain = NetworkingEntityMapper.toDomain(NetworkingMapper.toEntity(request));
        domain.setTenantId(event.getTenantId());
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        var saved = repository.save(domain);
        return NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(saved));
    }

    @Override
    public NetworkingResponse update(UUID id, NetworkingRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = NetworkingEntityMapper.toDomain(NetworkingMapper.toEntity(request));
        domain.setConnectionId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) {
            domain.setTenantId(java.util.UUID.fromString(tid));
        } else {
            domain.setTenantId(existing.getTenantId());
        }
        return NetworkingMapper.toDto(NetworkingEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
