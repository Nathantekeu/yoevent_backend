package com.yoevent.ticketing_service.service;

import com.yoevent.ticketing_service.dto.CouponRequest;
import com.yoevent.ticketing_service.dto.CouponResponse;
import com.yoevent.ticketing_service.entity.Coupon;
import com.yoevent.ticketing_service.mapper.CouponMapper;
import com.yoevent.ticketing_service.repository.CouponRepository;
import com.yoevent.ticketing_service.exception.ResourceNotFoundException;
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
        Coupon savedEntity = repository.save(entity);
        return CouponMapper.toDto(savedEntity);
    }

    public CouponResponse update(UUID id, CouponRequest request) {
        Coupon existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        
        Coupon updatedEntity = CouponMapper.toEntity(request);
        updatedEntity.setCouponId(id);
        // keep old created_at etc.
        
        return CouponMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Coupon not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
