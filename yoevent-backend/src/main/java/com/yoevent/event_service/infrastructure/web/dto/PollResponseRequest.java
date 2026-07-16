package com.yoevent.event_service.infrastructure.web.dto;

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
public class PollResponseRequest {
    private UUID pollId;
    private UUID userId;
    private String selectedOption;
    private LocalDateTime respondedAt;
    private UUID locationId;
    private UUID sessionId;
}
