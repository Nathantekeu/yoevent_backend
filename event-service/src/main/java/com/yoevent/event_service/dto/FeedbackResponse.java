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
public class FeedbackResponse {
    private UUID feedbackId;
    private UUID eventId;
    private UUID sessionId;
    private UUID userId;
    private Integer rating;
    private String comment;
    private LocalDateTime submittedAt;
}
