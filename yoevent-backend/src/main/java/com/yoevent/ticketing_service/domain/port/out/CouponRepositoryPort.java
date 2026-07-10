package com.yoevent.ticketing_service.domain.port.out;

import com.yoevent.ticketing_service.domain.model.Coupon;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for Coupon persistence.
 * Implemented by the infrastructure adapter (CouponRepositoryAdapter).
 */
public interface CouponRepositoryPort {

    Optional<Coupon> findById(UUID id);

    List<Coupon> findAll();

    Coupon save(Coupon entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
    List<Coupon> findByLocationId(UUID locationId);
}
