package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import com.yoevent.auth_service.domain.port.in.SubscriptionPlanUseCase;
import com.yoevent.auth_service.domain.port.out.SubscriptionPlanRepositoryPort;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class SubscriptionPlanService implements SubscriptionPlanUseCase {

    private final SubscriptionPlanRepositoryPort repository;

    @Override
    public List<SubscriptionPlan> findAll() {
        return repository.findAll();
    }

    @Override
    public SubscriptionPlan findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SubscriptionPlan not found with id: " + id));
    }

    @Override
    public SubscriptionPlan save(SubscriptionPlan plan) {
        return repository.save(plan);
    }

    @Override
    public SubscriptionPlan update(UUID id, SubscriptionPlan plan) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SubscriptionPlan not found with id: " + id));
        plan.setPlanId(id);
        return repository.save(plan);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("SubscriptionPlan not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
