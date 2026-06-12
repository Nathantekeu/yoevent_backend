package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.domain.model.Coupon;
import com.yoevent.ticketing_service.infrastructure.web.dto.CouponRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.CouponResponse;

public class CouponMapper {

    public static CouponResponse toResponse(Coupon domain) {
        if (domain == null) return null;
        CouponResponse dto = new CouponResponse();
        dto.setCouponId(domain.getCouponId());
        dto.setTenantId(domain.getTenantId());
        dto.setEventId(domain.getEventId());
        dto.setCode(domain.getCode());
        dto.setType(domain.getType());
        dto.setValue(domain.getValue());
        dto.setMaxUses(domain.getMaxUses());
        dto.setUsedCount(domain.getUsedCount());
        dto.setExpiryDate(domain.getExpiryDate());
        dto.setLocationId(domain.getLocationId());
        return dto;
    }

    public static Coupon toDomain(CouponRequest request) {
        if (request == null) return null;
        return Coupon.builder()
                .tenantId(request.getTenantId())
                .eventId(request.getEventId())
                .code(request.getCode())
                .type(request.getType())
                .value(request.getValue())
                .maxUses(request.getMaxUses())
                .usedCount(request.getUsedCount())
                .expiryDate(request.getExpiryDate())
                .locationId(request.getLocationId())
                .build();
    }
}
