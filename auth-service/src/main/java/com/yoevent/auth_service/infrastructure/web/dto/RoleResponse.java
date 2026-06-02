package com.yoevent.auth_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {
    private UUID roleId;
    private UUID tenantId;
    private String name;
    private String description;
    private String level;
}