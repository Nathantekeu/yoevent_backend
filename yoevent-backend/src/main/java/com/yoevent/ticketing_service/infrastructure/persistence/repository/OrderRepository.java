package com.yoevent.ticketing_service.infrastructure.persistence.repository;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;


@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByUserId(UUID userId);
    List<Order> findByEventId(UUID eventId);
    List<Order> findByTenantId(UUID tenantId);

    @Query(value = "SELECT COALESCE(SUM(platform_fee), 0) FROM orders WHERE platform_fee IS NOT NULL", nativeQuery = true)
    BigDecimal sumPlatformFees();
}