package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.NetworkingRequest;
import com.yoevent.event_service.infrastructure.web.dto.NetworkingResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Networking;
import com.yoevent.event_service.infrastructure.web.mapper.NetworkingMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.NetworkingRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class NetworkingService {

    private final NetworkingRepository repository;

    public List<NetworkingResponse> findAll() {
        return repository.findAll().stream()
                .map(NetworkingMapper::toDto)
                .collect(Collectors.toList());
    }

    public NetworkingResponse findById(UUID id) {
        Networking entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
        return NetworkingMapper.toDto(entity);
    }

    public NetworkingResponse save(NetworkingRequest request) {
        Networking entity = NetworkingMapper.toEntity(request);
        Networking saved_entity = repository.save(entity);
        return NetworkingMapper.toDto(saved_entity);
    }

    public NetworkingResponse update(UUID id, NetworkingRequest request) {
        Networking existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
        
        Networking updated_entity = NetworkingMapper.toEntity(request);
        updated_entity.setConnectionId(id);
        // keep old createdAt etc.
        
        return NetworkingMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Networking not found with id: " + id);
        }
        repository.deleteById(id);
    }
}