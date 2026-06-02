package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.ExhibitorRequest;
import com.yoevent.event_service.infrastructure.web.dto.ExhibitorResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Exhibitor;
import com.yoevent.event_service.infrastructure.web.mapper.ExhibitorMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.ExhibitorRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class ExhibitorService {

    private final ExhibitorRepository repository;

    public List<ExhibitorResponse> findAll() {
        return repository.findAll().stream()
                .map(ExhibitorMapper::toDto)
                .collect(Collectors.toList());
    }

    public ExhibitorResponse findById(UUID id) {
        Exhibitor entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        return ExhibitorMapper.toDto(entity);
    }

    public ExhibitorResponse save(ExhibitorRequest request) {
        Exhibitor entity = ExhibitorMapper.toEntity(request);
        Exhibitor saved_entity = repository.save(entity);
        return ExhibitorMapper.toDto(saved_entity);
    }

    public ExhibitorResponse update(UUID id, ExhibitorRequest request) {
        Exhibitor existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exhibitor not found with id: " + id));
        
        Exhibitor updated_entity = ExhibitorMapper.toEntity(request);
        updated_entity.setExhibitorId(id);
        // keep old createdAt etc.
        
        return ExhibitorMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Exhibitor not found with id: " + id);
        }
        repository.deleteById(id);
    }
}