package com.yoevent.ticketing_service.service;

import com.yoevent.ticketing_service.dto.TicketTypeRequest;
import com.yoevent.ticketing_service.dto.TicketTypeResponse;
import com.yoevent.ticketing_service.entity.TicketType;
import com.yoevent.ticketing_service.mapper.TicketTypeMapper;
import com.yoevent.ticketing_service.repository.TicketTypeRepository;
import com.yoevent.ticketing_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketTypeService {

    private final TicketTypeRepository repository;

    public List<TicketTypeResponse> findAll() {
        return repository.findAll().stream()
                .map(TicketTypeMapper::toDto)
                .collect(Collectors.toList());
    }

    public TicketTypeResponse findById(UUID id) {
        TicketType entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + id));
        return TicketTypeMapper.toDto(entity);
    }

    public TicketTypeResponse save(TicketTypeRequest request) {
        TicketType entity = TicketTypeMapper.toEntity(request);
        TicketType savedEntity = repository.save(entity);
        return TicketTypeMapper.toDto(savedEntity);
    }

    public TicketTypeResponse update(UUID id, TicketTypeRequest request) {
        TicketType existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + id));
        
        TicketType updatedEntity = TicketTypeMapper.toEntity(request);
        updatedEntity.setTicketId(id);
        // keep old created_at etc.
        
        return TicketTypeMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("TicketType not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
