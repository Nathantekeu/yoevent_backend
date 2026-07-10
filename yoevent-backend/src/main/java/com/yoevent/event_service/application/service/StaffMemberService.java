package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.StaffMemberUseCase;
import com.yoevent.event_service.domain.port.out.StaffMemberRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.BadRequestException;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.StaffMemberEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.StaffMemberRequest;
import com.yoevent.event_service.infrastructure.web.dto.StaffMemberResponse;
import com.yoevent.event_service.infrastructure.web.mapper.StaffMemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffMemberService implements StaffMemberUseCase {

    private final StaffMemberRepositoryPort repository;

    @Override
    public List<StaffMemberResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> StaffMemberMapper.toDto(StaffMemberEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public List<StaffMemberResponse> findByEventId(UUID eventId) {
        return repository.findByEventId(eventId).stream()
                .map(d -> StaffMemberMapper.toDto(StaffMemberEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public StaffMemberResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> StaffMemberMapper.toDto(StaffMemberEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found with id: " + id));
    }

    @Override
    public StaffMemberResponse save(StaffMemberRequest request) {
        var domain = StaffMemberEntityMapper.toDomain(StaffMemberMapper.toEntity(request));
        domain.setStatus("ASSIGNED");
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        return StaffMemberMapper.toDto(StaffMemberEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public StaffMemberResponse update(UUID id, StaffMemberRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found with id: " + id));
        var domain = StaffMemberEntityMapper.toDomain(StaffMemberMapper.toEntity(request));
        domain.setStaffId(id);
        domain.setTenantId(existing.getTenantId());
        return StaffMemberMapper.toDto(StaffMemberEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    @Transactional
    public StaffMemberResponse checkIn(UUID id) {
        var member = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found with id: " + id));
        if ("CHECKED_IN".equals(member.getStatus())) {
            throw new BadRequestException("Staff member already checked in");
        }
        member.setCheckInTime(LocalDateTime.now());
        member.setStatus("CHECKED_IN");
        return StaffMemberMapper.toDto(StaffMemberEntityMapper.toEntity(repository.save(member)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Staff member not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<StaffMemberResponse> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(d -> StaffMemberMapper.toDto(StaffMemberEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }
}
