package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.domain.model.Coupon;
import com.yoevent.ticketing_service.domain.port.in.CouponUseCase;
import com.yoevent.ticketing_service.domain.port.out.CouponRepositoryPort;
import com.yoevent.common.tenant.TenantContext;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CouponService implements CouponUseCase {

    private final CouponRepositoryPort repository;

    @Override
    public List<Coupon> findAll() {
        return repository.findAll();
    }

    @Override
    public Coupon findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
    }

    @Override
    public Coupon save(Coupon coupon) {
        if (coupon.getTenantId() == null) {
            String contextTenantId = TenantContext.getTenantId();
            if (contextTenantId != null && !contextTenantId.isBlank()) {
                coupon.setTenantId(UUID.fromString(contextTenantId));
            }
        }
        return repository.save(coupon);
    }

    @Override
    public Coupon update(UUID id, Coupon coupon) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        coupon.setCouponId(id);
        return repository.save(coupon);
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Coupon not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<Coupon> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId);
    }
}
