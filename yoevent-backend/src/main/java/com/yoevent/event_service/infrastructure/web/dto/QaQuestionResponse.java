package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QaQuestionResponse {
    private UUID questionId;
    private UUID sessionId;
    private UUID userId;
    private String questionText;
    private Boolean isAnonymous;
    private Boolean isAnswered;
    private String answerText;
    private Integer upvotes;
    private LocalDateTime createdAt;
    private UUID tenantId;
    private UUID locationId;
}