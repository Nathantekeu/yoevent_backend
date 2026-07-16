package com.yoevent.auth_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlanResponse {
    private UUID planId;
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