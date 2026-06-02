package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import com.yoevent.ticketing_service.infrastructure.web.mapper.TicketTypeMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service managing ticket types, coordinating with Redis capacity cache invalidation.
 *
 * @author Thomas Djotio Ndié
 * @since 2026-05-27
 */
@Service
@RequiredArgsConstructor
public class TicketTypeService {

    private final TicketTypeRepository repository;
    private final TicketCapacityService ticketCapacityService;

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

    @Transactional
    public TicketTypeResponse save(TicketTypeRequest request) {
        TicketType entity = TicketTypeMapper.toEntity(request);
        TicketType saved_entity = repository.save(entity);
        ticketCapacityService.invalidateCache(saved_entity.getTicketId());
        return TicketTypeMapper.toDto(saved_entity);
    }

    @Transactional
    public TicketTypeResponse update(UUID id, TicketTypeRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + id));
        
        TicketType updated_entity = TicketTypeMapper.toEntity(request);
        updated_entity.setTicketId(id);
        
        TicketType saved = repository.save(updated_entity);
        ticketCapacityService.invalidateCache(id);
        return TicketTypeMapper.toDto(saved);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("TicketType not found with id: " + id);
        }
        repository.deleteById(id);
        ticketCapacityService.invalidateCache(id);
    }
}