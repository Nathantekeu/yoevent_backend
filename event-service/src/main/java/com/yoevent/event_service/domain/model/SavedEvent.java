package com.yoevent.event_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Domain model: SavedEvent. Pure POJO - no framework dependencies. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedEvent {
    private UUID tenantId;

    private UUID id;

    private UUID userId;

    private Event event;

    private LocalDateTime createdAt;
}