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
/** Domain model: QaQuestion. Pure POJO — no framework dependencies. */
public class QaQuestion {
    private UUID tenantId;


    private UUID questionId;

    private Session session;

    private UUID userId;

    private String questionText;

    private Boolean isAnonymous;

    private Boolean isAnswered;

    private String answerText;

    private Integer upvotes;

    private LocalDateTime createdAt;

    private UUID locationId;
}