package com.yoevent.event_service.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavedEventResponse {
    private UUID id;
    private UUID tenantId;
    private UUID userId;
    private UUID eventId;
    private String eventTitle; // useful for frontend
    private LocalDateTime createdAt;
}