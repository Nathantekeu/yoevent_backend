package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.PersonUseCase;
import com.yoevent.event_service.domain.port.out.PersonRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.PersonEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.PersonRequest;
import com.yoevent.event_service.infrastructure.web.dto.PersonResponse;
import com.yoevent.event_service.infrastructure.web.mapper.PersonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("eventPersonService")
@RequiredArgsConstructor
public class PersonService implements PersonUseCase {

    private final PersonRepositoryPort repository;

    @Override
    public List<PersonResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> PersonMapper.toDto(PersonEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public PersonResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> PersonMapper.toDto(PersonEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));
    }

    @Override
    public PersonResponse save(PersonRequest request) {
        var existing = repository.findByEmail(request.getEmail());
        if (existing.isPresent()) {
            return PersonMapper.toDto(PersonEntityMapper.toEntity(existing.get()));
        }
        var domain = PersonEntityMapper.toDomain(PersonMapper.toEntity(request));
        domain.setTenantId(UUID.fromString(TenantContext.getTenantId()));
        return PersonMapper.toDto(PersonEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public PersonResponse update(UUID id, PersonRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));
        var domain = PersonEntityMapper.toDomain(PersonMapper.toEntity(request));
        domain.setId(id);
        domain.setTenantId(existing.getTenantId());
        return PersonMapper.toDto(PersonEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Person not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
