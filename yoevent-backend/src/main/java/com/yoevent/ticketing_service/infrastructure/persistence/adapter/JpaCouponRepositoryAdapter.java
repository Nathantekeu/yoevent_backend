package com.yoevent.ticketing_service.infrastructure.persistence.adapter;

import com.yoevent.ticketing_service.domain.model.Coupon;
import com.yoevent.ticketing_service.domain.port.out.CouponRepositoryPort;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCouponRepositoryAdapter implements CouponRepositoryPort {

    private final CouponRepository repository;

    @Override
    public Optional<Coupon> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Coupon> findAll() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Coupon save(Coupon coupon) {
        return toDomain(repository.save(toEntity(coupon)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    private Coupon toDomain(com.yoevent.ticketing_service.infrastructure.persistence.entity.Coupon e) {
        return Coupon.builder()
                .couponId(e.getCouponId())
                .tenantId(e.getTenantId())
                .eventId(e.getEventId())
                .code(e.getCode())
                .type(e.getType())
                .value(e.getValue())
                .maxUses(e.getMaxUses())
                .usedCount(e.getUsedCount())
                .expiryDate(e.getExpiryDate())
                .locationId(e.getLocationId())
                .build();
    }

    private com.yoevent.ticketing_service.infrastructure.persistence.entity.Coupon toEntity(Coupon d) {
        return com.yoevent.ticketing_service.infrastructure.persistence.entity.Coupon.builder()
                .couponId(d.getCouponId())
                .tenantId(d.getTenantId())
                .eventId(d.getEventId())
                .code(d.getCode())
                .type(d.getType())
                .value(d.getValue())
                .maxUses(d.getMaxUses())
                .usedCount(d.getUsedCount())
                .expiryDate(d.getExpiryDate())
                .locationId(d.getLocationId())
                .build();
    }

    @Override
    public List<Coupon> findByLocationId(UUID locationId) {
        return repository.findByLocationId(locationId).stream().map(this::toDomain).collect(Collectors.toList());
    }
}
