package com.yoevent.ticketing_service.infrastructure.persistence.repository;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;


@Repository
public interface CouponRepository extends JpaRepository<Coupon, UUID> {
    List<Coupon> findByLocationId(UUID locationId);
}