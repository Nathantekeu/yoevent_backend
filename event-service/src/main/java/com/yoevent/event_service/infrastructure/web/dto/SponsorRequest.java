package com.yoevent.event_service.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SponsorRequest {
    private UUID eventId;
    private UUID userId;
    private UUID packageId;
    @NotBlank(message = "companyName is required")
    private String companyName;
    private String logo;
    private BigDecimal sponsorshipAmount;
    private String status;
    private String contactName;
    @Email(message = "email must be valid")
    private String email;
    private String phone;
    private String message;
}