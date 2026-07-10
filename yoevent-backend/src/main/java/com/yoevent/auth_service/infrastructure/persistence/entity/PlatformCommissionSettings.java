package com.yoevent.auth_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "platform_commission_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformCommissionSettings {

    @Id
    @Column(name = "id")
    private UUID id;

    /** Percentage taken from each sale for FREE and BASIC plan tenants (e.g. 10.00 = 10%). */
    @Column(name = "base_commission_rate", precision = 5, scale = 2)
    private BigDecimal baseCommissionRate;

    /** Fixed amount taken from each sale for PREMIUM plan tenants (e.g. 2.00). */
    @Column(name = "premium_commission_flat_fee", precision = 19, scale = 4)
    private BigDecimal premiumCommissionFlatFee;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
