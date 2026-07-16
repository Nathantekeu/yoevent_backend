package com.yoevent.event_service.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    private UUID tenantId;
    private UUID id;
    private String name;
    private String category;
    private String description;
}
