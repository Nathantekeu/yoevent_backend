package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class OrganizationResponse {
    private UUID id;
    private UUID tenantId;
    private String name;
    private String type;
    private String website;
    private String logo;
    private LocalDateTime createdAt;
}
