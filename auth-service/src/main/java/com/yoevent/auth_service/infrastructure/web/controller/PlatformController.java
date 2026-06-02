package com.yoevent.auth_service.infrastructure.web.controller;

import com.yoevent.auth_service.domain.port.in.PlatformUseCase;
import com.yoevent.auth_service.infrastructure.persistence.entity.PlatformCommissionSettings;
import com.yoevent.auth_service.infrastructure.persistence.repository.PlatformCommissionSettingsRepository;
import com.yoevent.auth_service.infrastructure.web.dto.CommissionSettingsRequest;
import com.yoevent.auth_service.infrastructure.web.dto.CommissionSettingsResponse;
import com.yoevent.auth_service.infrastructure.web.dto.PlatformRequest;
import com.yoevent.auth_service.infrastructure.web.dto.PlatformResponse;
import com.yoevent.auth_service.infrastructure.web.mapper.PlatformMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/v1/platforms")
@RequiredArgsConstructor
public class PlatformController {

    private final PlatformUseCase platformUseCase;
    private final PlatformCommissionSettingsRepository commissionRepository;

    // Fixed singleton ID for the one-and-only commission settings row
    private static final UUID COMMISSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @GetMapping
    public ResponseEntity<List<PlatformResponse>> getAll() {
        return ResponseEntity.ok(platformUseCase.findAll().stream()
                .map(PlatformMapper::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlatformResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(PlatformMapper.toResponse(platformUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<PlatformResponse> create(@RequestBody PlatformRequest request) {
        return new ResponseEntity<>(PlatformMapper.toResponse(
                platformUseCase.save(PlatformMapper.toDomain(request))), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlatformResponse> update(@PathVariable UUID id, @RequestBody PlatformRequest request) {
        return ResponseEntity.ok(PlatformMapper.toResponse(
                platformUseCase.update(id, PlatformMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        platformUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/commission")
    public ResponseEntity<CommissionSettingsResponse> getCommissionSettings() {
        PlatformCommissionSettings settings = commissionRepository.findById(COMMISSION_ID)
                .orElse(PlatformCommissionSettings.builder()
                        .id(COMMISSION_ID)
                        .baseCommissionRate(new BigDecimal("10.00"))
                        .premiumCommissionFlatFee(new BigDecimal("2.00"))
                        .build());
        return ResponseEntity.ok(CommissionSettingsResponse.builder()
                .baseCommissionRate(settings.getBaseCommissionRate())
                .premiumCommissionFlatFee(settings.getPremiumCommissionFlatFee())
                .updatedAt(settings.getUpdatedAt())
                .build());
    }

    @PutMapping("/commission")
    public ResponseEntity<CommissionSettingsResponse> updateCommissionSettings(
            @RequestBody CommissionSettingsRequest request) {
        PlatformCommissionSettings settings = PlatformCommissionSettings.builder()
                .id(COMMISSION_ID)
                .baseCommissionRate(request.getBaseCommissionRate())
                .premiumCommissionFlatFee(request.getPremiumCommissionFlatFee())
                .updatedAt(LocalDateTime.now())
                .build();
        settings = commissionRepository.save(settings);
        return ResponseEntity.ok(CommissionSettingsResponse.builder()
                .baseCommissionRate(settings.getBaseCommissionRate())
                .premiumCommissionFlatFee(settings.getPremiumCommissionFlatFee())
                .updatedAt(settings.getUpdatedAt())
                .build());
    }
}
