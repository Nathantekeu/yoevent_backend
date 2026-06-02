package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.infrastructure.web.dto.SponsorshipPackageResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage;
import com.yoevent.event_service.infrastructure.web.mapper.SponsorshipPackageMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SponsorshipPackageRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class SponsorshipPackageService {

    private final SponsorshipPackageRepository repository;

    public List<SponsorshipPackageResponse> findAll() {
        return repository.findAll().stream()
                .map(SponsorshipPackageMapper::toDto)
                .collect(Collectors.toList());
    }

    public SponsorshipPackageResponse findById(UUID id) {
        SponsorshipPackage entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SponsorshipPackage not found with id: " + id));
        return SponsorshipPackageMapper.toDto(entity);
    }

    public SponsorshipPackageResponse save(SponsorshipPackageRequest request) {
        SponsorshipPackage entity = SponsorshipPackageMapper.toEntity(request);
        SponsorshipPackage saved_entity = repository.save(entity);
        return SponsorshipPackageMapper.toDto(saved_entity);
    }

    public SponsorshipPackageResponse update(UUID id, SponsorshipPackageRequest request) {
        SponsorshipPackage existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SponsorshipPackage not found with id: " + id));
        
        SponsorshipPackage updated_entity = SponsorshipPackageMapper.toEntity(request);
        updated_entity.setPackageId(id);
        // keep old createdAt etc.
        
        return SponsorshipPackageMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SponsorshipPackage not found with id: " + id);
        }
        repository.deleteById(id);
    }
}