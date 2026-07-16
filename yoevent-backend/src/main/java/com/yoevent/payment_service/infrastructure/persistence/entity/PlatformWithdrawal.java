package com.yoevent.payment_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "platform_withdrawal")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformWithdrawal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "withdrawal_id")
    private UUID withdrawalId;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "note")
    private String note;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    @Column(name = "tenant_id")
    private UUID tenantId;
}
