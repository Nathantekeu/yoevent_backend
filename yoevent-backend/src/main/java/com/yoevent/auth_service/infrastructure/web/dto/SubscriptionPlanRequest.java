package com.yoevent.auth_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlanRequest {
    private String name;
    private BigDecimal price;
    private String billingCycle;
    private Integer maxEvents;
    private Integer maxUsers;
    private Integer maxAttendeesPerEvent;
    private String featuresEnabled;
    private String description;
    private String currency;
    private String status;
}