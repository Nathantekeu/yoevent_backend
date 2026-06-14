package com.yoevent.auth_service.infrastructure.persistence.repository;

import com.yoevent.auth_service.infrastructure.persistence.entity.SubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, UUID> {
    Optional<SubscriptionPlan> findFirstByName(String name);
}