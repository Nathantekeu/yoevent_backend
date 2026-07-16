package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class RoleRequest {
    private UUID tenantId;
    private String name;
    private String category;
    private String description;
}
