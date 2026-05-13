package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.NetworkingRequest;
import com.yoevent.event_service.dto.NetworkingResponse;
import com.yoevent.event_service.entity.Networking;
import com.yoevent.event_service.mapper.NetworkingMapper;
import com.yoevent.event_service.repository.NetworkingRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        Networking savedEntity = repository.save(entity);
        return NetworkingMapper.toDto(savedEntity);
    }

    public NetworkingResponse update(UUID id, NetworkingRequest request) {
        Networking existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Networking not found with id: " + id));
        
        Networking updatedEntity = NetworkingMapper.toEntity(request);
        updatedEntity.setConnectionId(id);
        // keep old created_at etc.
        
        return NetworkingMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Networking not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
