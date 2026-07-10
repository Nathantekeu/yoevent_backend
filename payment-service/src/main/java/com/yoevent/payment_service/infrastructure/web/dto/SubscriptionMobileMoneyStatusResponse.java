package com.yoevent.payment_service.infrastructure.web.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class SubscriptionMobileMoneyStatusResponse {
    private UUID subscriptionId;
    private String status;
    private String provider;
    private String reference;
}
