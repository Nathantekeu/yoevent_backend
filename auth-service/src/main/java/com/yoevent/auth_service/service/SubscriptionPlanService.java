package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.SubscriptionPlanRequest;
import com.yoevent.auth_service.dto.SubscriptionPlanResponse;
import com.yoevent.auth_service.entity.SubscriptionPlan;
import com.yoevent.auth_service.mapper.SubscriptionPlanMapper;
import com.yoevent.auth_service.repository.SubscriptionPlanRepository;
import com.yoevent.auth_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository repository;

    public List<SubscriptionPlanResponse> findAll() {
        return repository.findAll().stream()
                .map(SubscriptionPlanMapper::toDto)
                .collect(Collectors.toList());
    }

    public SubscriptionPlanResponse findById(UUID id) {
        SubscriptionPlan entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SubscriptionPlan not found with id: " + id));
        return SubscriptionPlanMapper.toDto(entity);
    }

    public SubscriptionPlanResponse save(SubscriptionPlanRequest request) {
        SubscriptionPlan entity = SubscriptionPlanMapper.toEntity(request);
        SubscriptionPlan savedEntity = repository.save(entity);
        return SubscriptionPlanMapper.toDto(savedEntity);
    }

    public SubscriptionPlanResponse update(UUID id, SubscriptionPlanRequest request) {
        SubscriptionPlan existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SubscriptionPlan not found with id: " + id));
        
        SubscriptionPlan updatedEntity = SubscriptionPlanMapper.toEntity(request);
        updatedEntity.setPlanId(id);
        // keep old created_at etc.
        
        return SubscriptionPlanMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SubscriptionPlan not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
