package com.yoevent.payment_service.infrastructure.web.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class MobileMoneyStatusResponse {
    private UUID paymentId;
    private String status;
    private String provider;
    private String reference;
}
