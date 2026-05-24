package com.yoevent.auth_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {
    private UUID tenantId;
    private UUID platformId;
    private UUID planId;
    private String name;
    private String slug;
    private String logo;
    private String bannerUrl;
    private String industryType;
    private String type;
    private String status;
    private LocalDateTime createdAt;
}
