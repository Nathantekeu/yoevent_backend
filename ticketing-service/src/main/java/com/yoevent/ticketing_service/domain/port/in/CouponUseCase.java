package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.infrastructure.web.dto.CouponRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.CouponResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Coupon;
import com.yoevent.ticketing_service.infrastructure.web.mapper.CouponMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.CouponRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): CouponUseCase.
 * Implemented by the application service CouponService.
 */
public interface CouponUseCase {

    List<CouponResponse> findAll();
    CouponResponse findById(UUID id);
    CouponResponse save(CouponRequest request);
    CouponResponse update(UUID id, CouponRequest request);
    void deleteById(UUID id);
}
