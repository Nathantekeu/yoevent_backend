package com.yoevent.event_service.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavedEventRequest {
    private UUID tenantId;
    private UUID userId;
    private UUID eventId;
}