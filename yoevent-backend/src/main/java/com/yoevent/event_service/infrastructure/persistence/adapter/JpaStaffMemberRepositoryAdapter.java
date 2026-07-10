package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.StaffMember;
import com.yoevent.event_service.domain.port.out.StaffMemberRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.StaffMemberEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.StaffMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaStaffMemberRepositoryAdapter implements StaffMemberRepositoryPort {

    private final StaffMemberRepository repository;

    @Override
    public Optional<StaffMember> findById(UUID id) {
        return repository.findById(id).map(StaffMemberEntityMapper::toDomain);
    }

    @Override
    public List<StaffMember> findAll() {
        return repository.findAll().stream().map(StaffMemberEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<StaffMember> findByEventId(UUID eventId) {
        return repository.findByEventEventId(eventId).stream().map(StaffMemberEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public StaffMember save(StaffMember entity) {
        return StaffMemberEntityMapper.toDomain(repository.save(StaffMemberEntityMapper.toEntity(entity)));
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
    public List<StaffMember> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream()
                .map(StaffMemberEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
