package com.yoevent.auth_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlan {
    private UUID planId;
    private UUID tenantId;
    private String name;
    private BigDecimal price;
    private String billingCycle;
    private Integer maxEvents;
    private Integer maxUsers;
    private Integer maxAttendeesPerEvent;
    private String featuresEnabled;
    private LocalDateTime createdAt;
    private String description;
    private String currency;
    private String status;
}
