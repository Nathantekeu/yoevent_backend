package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.ticketing_service.domain.port.in.CouponUseCase;
import com.yoevent.ticketing_service.infrastructure.web.dto.CouponRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.CouponResponse;
import com.yoevent.ticketing_service.infrastructure.web.mapper.CouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponUseCase couponUseCase;

    @GetMapping
    public ResponseEntity<List<CouponResponse>> getAll() {
        return ResponseEntity.ok(couponUseCase.findAll().stream()
                .map(CouponMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CouponResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(CouponMapper.toResponse(couponUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<CouponResponse> create(@RequestBody CouponRequest request) {
        return new ResponseEntity<>(
                CouponMapper.toResponse(couponUseCase.save(CouponMapper.toDomain(request))),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CouponResponse> update(@PathVariable UUID id, @RequestBody CouponRequest request) {
        return ResponseEntity.ok(CouponMapper.toResponse(couponUseCase.update(id, CouponMapper.toDomain(request))));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<CouponResponse>> getByLocation(@PathVariable UUID locationId) {
        return ResponseEntity.ok(couponUseCase.findByLocationId(locationId).stream()
                .map(CouponMapper::toResponse).collect(Collectors.toList()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        couponUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
