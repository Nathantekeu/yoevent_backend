package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.domain.model.Coupon;

import java.util.List;
import java.util.UUID;

public interface CouponUseCase {

    List<Coupon> findAll();

    Coupon findById(UUID id);

    Coupon save(Coupon coupon);

    Coupon update(UUID id, Coupon coupon);

    void deleteById(UUID id);
    List<Coupon> findByLocationId(UUID locationId);
}
