package com.yoevent.auth_service.domain.port.out;

import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionPlanRepositoryPort {
    Optional<SubscriptionPlan> findById(UUID id);
    Optional<SubscriptionPlan> findByName(String name);
    boolean existsById(UUID id);
    SubscriptionPlan save(SubscriptionPlan plan);
    void deleteById(UUID id);
    List<SubscriptionPlan> findAll();
}
