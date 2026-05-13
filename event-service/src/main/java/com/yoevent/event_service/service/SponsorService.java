package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.SponsorRequest;
import com.yoevent.event_service.dto.SponsorResponse;
import com.yoevent.event_service.entity.Sponsor;
import com.yoevent.event_service.mapper.SponsorMapper;
import com.yoevent.event_service.repository.SponsorRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SponsorService {

    private final SponsorRepository repository;

    public List<SponsorResponse> findAll() {
        return repository.findAll().stream()
                .map(SponsorMapper::toDto)
                .collect(Collectors.toList());
    }

    public SponsorResponse findById(UUID id) {
        Sponsor entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
        return SponsorMapper.toDto(entity);
    }

    public SponsorResponse save(SponsorRequest request) {
        Sponsor entity = SponsorMapper.toEntity(request);
        Sponsor savedEntity = repository.save(entity);
        return SponsorMapper.toDto(savedEntity);
    }

    public SponsorResponse update(UUID id, SponsorRequest request) {
        Sponsor existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
        
        Sponsor updatedEntity = SponsorMapper.toEntity(request);
        updatedEntity.setSponsorId(id);
        // keep old created_at etc.
        
        return SponsorMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Sponsor not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
