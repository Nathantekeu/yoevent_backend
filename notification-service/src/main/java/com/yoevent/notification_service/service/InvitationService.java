package com.yoevent.notification_service.service;

import com.yoevent.notification_service.dto.InvitationRequest;
import com.yoevent.notification_service.dto.InvitationResponse;
import com.yoevent.notification_service.entity.Invitation;
import com.yoevent.notification_service.mapper.InvitationMapper;
import com.yoevent.notification_service.repository.InvitationRepository;
import com.yoevent.notification_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvitationService {

    private final InvitationRepository repository;

    public List<InvitationResponse> findAll() {
        return repository.findAll().stream()
                .map(InvitationMapper::toDto)
                .collect(Collectors.toList());
    }

    public InvitationResponse findById(UUID id) {
        Invitation entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found with id: " + id));
        return InvitationMapper.toDto(entity);
    }

    public InvitationResponse save(InvitationRequest request) {
        Invitation entity = InvitationMapper.toEntity(request);
        Invitation savedEntity = repository.save(entity);
        return InvitationMapper.toDto(savedEntity);
    }

    public InvitationResponse update(UUID id, InvitationRequest request) {
        Invitation existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found with id: " + id));
        
        Invitation updatedEntity = InvitationMapper.toEntity(request);
        updatedEntity.setInvitationId(id);
        // keep old created_at etc.
        
        return InvitationMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Invitation not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
