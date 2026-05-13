package com.yoevent.event_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PollResponse {
    private UUID pollId;
    private UUID eventId;
    private UUID sessionId;
    private String question;
    private String options;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
