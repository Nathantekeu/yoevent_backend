package com.yoevent.payment_service.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CampayInitiateResponse {
    private String reference;

    @JsonProperty("ussd_code")
    private String ussdCode;

    private String status;
    private String operator;
}
