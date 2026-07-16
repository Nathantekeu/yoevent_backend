package com.yoevent.event_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization {
    private UUID tenantId;
    private UUID id;
    private String name;
    private String type;
    private String website;
    private String logo;
    private LocalDateTime createdAt;
}
