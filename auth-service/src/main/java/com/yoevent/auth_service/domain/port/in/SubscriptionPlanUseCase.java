package com.yoevent.auth_service.domain.port.in;

import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import java.util.List;
import java.util.UUID;

public interface SubscriptionPlanUseCase {
    List<SubscriptionPlan> findAll();
    SubscriptionPlan findById(UUID id);
    SubscriptionPlan save(SubscriptionPlan plan);
    SubscriptionPlan update(UUID id, SubscriptionPlan plan);
    void deleteById(UUID id);
}
