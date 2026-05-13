package com.yoevent.ticketing_service.service;

import com.yoevent.ticketing_service.dto.RegistrationRequest;
import com.yoevent.ticketing_service.dto.RegistrationResponse;
import com.yoevent.ticketing_service.entity.Registration;
import com.yoevent.ticketing_service.mapper.RegistrationMapper;
import com.yoevent.ticketing_service.repository.RegistrationRepository;
import com.yoevent.ticketing_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository repository;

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

    public RegistrationResponse save(RegistrationRequest request) {
        Registration entity = RegistrationMapper.toEntity(request);
        Registration savedEntity = repository.save(entity);
        return RegistrationMapper.toDto(savedEntity);
    }

    public RegistrationResponse update(UUID id, RegistrationRequest request) {
        Registration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        
        Registration updatedEntity = RegistrationMapper.toEntity(request);
        updatedEntity.setRegistrationId(id);
        // keep old created_at etc.
        
        return RegistrationMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Registration not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
