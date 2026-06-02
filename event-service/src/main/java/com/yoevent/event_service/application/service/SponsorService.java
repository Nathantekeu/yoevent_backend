package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.SponsorRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Sponsor;
import com.yoevent.event_service.infrastructure.web.mapper.SponsorMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SponsorRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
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
        Sponsor saved_entity = repository.save(entity);
        return SponsorMapper.toDto(saved_entity);
    }

    public SponsorResponse update(UUID id, SponsorRequest request) {
        Sponsor existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
        
        Sponsor updated_entity = SponsorMapper.toEntity(request);
        updated_entity.setSponsorId(id);
        // keep old createdAt etc.
        
        return SponsorMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Sponsor not found with id: " + id);
        }
        repository.deleteById(id);
    }
}