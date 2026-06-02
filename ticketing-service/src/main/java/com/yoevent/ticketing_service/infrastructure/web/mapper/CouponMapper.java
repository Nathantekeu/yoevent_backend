package com.yoevent.ticketing_service.infrastructure.web.mapper;

import com.yoevent.ticketing_service.infrastructure.web.dto.CouponRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.CouponResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Coupon;


public class CouponMapper {

    public static CouponResponse toDto(Coupon entity) {
        if (entity == null) return null;
        CouponResponse dto = new CouponResponse();
        dto.setCouponId(entity.getCouponId());
        dto.setTenantId(entity.getTenantId());
        dto.setEventId(entity.getEventId());
        dto.setCode(entity.getCode());
        dto.setType(entity.getType());
        dto.setValue(entity.getValue());
        dto.setMaxUses(entity.getMaxUses());
        dto.setUsedCount(entity.getUsedCount());
        dto.setExpiryDate(entity.getExpiryDate());
        return dto;
    }

    public static Coupon toEntity(CouponRequest request) {
        if (request == null) return null;
        Coupon entity = new Coupon();
        entity.setTenantId(request.getTenantId());
        entity.setEventId(request.getEventId());
        entity.setCode(request.getCode());
        entity.setType(request.getType());
        entity.setValue(request.getValue());
        entity.setMaxUses(request.getMaxUses());
        entity.setUsedCount(request.getUsedCount());
        entity.setExpiryDate(request.getExpiryDate());
        return entity;
    }
}