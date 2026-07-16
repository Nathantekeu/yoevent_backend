package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class RoleResponse {
    private UUID id;
    private UUID tenantId;
    private String name;
    private String category;
    private String description;
}
