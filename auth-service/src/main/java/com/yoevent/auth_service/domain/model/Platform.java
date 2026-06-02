package com.yoevent.auth_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Platform {
    private UUID uuid;
    private UUID tenantId;
    private String name;
    private String version;
    private LocalDateTime createdAt;
}
