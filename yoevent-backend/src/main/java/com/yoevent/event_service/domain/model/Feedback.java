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
/** Domain model: Feedback. Pure POJO — no framework dependencies. */
public class Feedback {
    private UUID tenantId;


    private UUID feedbackId;

    private Event event;

    private Session session;

    private UUID userId;

    private Integer rating;

    private String comment;

    private LocalDateTime submittedAt;

    private UUID locationId;
}