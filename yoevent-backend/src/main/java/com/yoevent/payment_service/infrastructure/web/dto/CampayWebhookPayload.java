package com.yoevent.payment_service.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/** Campay POSTs this same shape to the configured webhook URL as it returns from GET /transaction/{ref}/. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CampayWebhookPayload {
    private String reference;
    private String status;
    private String amount;
    private String currency;
    private String operator;
    private String code;

    @JsonProperty("operator_reference")
    private String operatorReference;

    private String endpoint;
    private String signature;

    @JsonProperty("external_reference")
    private String externalReference;

    @JsonProperty("phone_number")
    private String phoneNumber;
}
