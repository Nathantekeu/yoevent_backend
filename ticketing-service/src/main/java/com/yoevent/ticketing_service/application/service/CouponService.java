package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.infrastructure.web.dto.CouponRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.CouponResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Coupon;
import com.yoevent.ticketing_service.infrastructure.web.mapper.CouponMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.CouponRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository repository;

    public List<CouponResponse> findAll() {
        return repository.findAll().stream()
                .map(CouponMapper::toDto)
                .collect(Collectors.toList());
    }

    public CouponResponse findById(UUID id) {
        Coupon entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        return CouponMapper.toDto(entity);
    }

    public CouponResponse save(CouponRequest request) {
        Coupon entity = CouponMapper.toEntity(request);
        Coupon saved_entity = repository.save(entity);
        return CouponMapper.toDto(saved_entity);
    }

    public CouponResponse update(UUID id, CouponRequest request) {
        Coupon existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        
        Coupon updated_entity = CouponMapper.toEntity(request);
        updated_entity.setCouponId(id);
        // keep old createdAt etc.
        
        return CouponMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Coupon not found with id: " + id);
        }
        repository.deleteById(id);
    }
}