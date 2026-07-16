package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class OrganizationRequest {
    private UUID tenantId;
    private String name;
    private String type;
    private String website;
    private String logo;
}
