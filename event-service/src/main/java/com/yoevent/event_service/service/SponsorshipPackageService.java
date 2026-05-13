package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.SponsorshipPackageRequest;
import com.yoevent.event_service.dto.SponsorshipPackageResponse;
import com.yoevent.event_service.entity.SponsorshipPackage;
import com.yoevent.event_service.mapper.SponsorshipPackageMapper;
import com.yoevent.event_service.repository.SponsorshipPackageRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        SponsorshipPackage savedEntity = repository.save(entity);
        return SponsorshipPackageMapper.toDto(savedEntity);
    }

    public SponsorshipPackageResponse update(UUID id, SponsorshipPackageRequest request) {
        SponsorshipPackage existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SponsorshipPackage not found with id: " + id));
        
        SponsorshipPackage updatedEntity = SponsorshipPackageMapper.toEntity(request);
        updatedEntity.setPackageId(id);
        // keep old created_at etc.
        
        return SponsorshipPackageMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SponsorshipPackage not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
