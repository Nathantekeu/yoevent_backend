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
/** Domain model: PollResponse. Pure POJO — no framework dependencies. */
public class PollResponse {
    private UUID tenantId;


    private UUID responseId;

    private Poll poll;

    private UUID userId;

    private String selectedOption;

    private LocalDateTime respondedAt;

    private UUID locationId;
    private UUID sessionId;
}