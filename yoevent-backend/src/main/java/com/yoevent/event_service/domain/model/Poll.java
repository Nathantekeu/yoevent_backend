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
/** Domain model: Poll. Pure POJO — no framework dependencies. */
public class Poll {
    private UUID tenantId;


    private UUID pollId;

    private Event event;

    private Session session;

    private String question;

    private String options;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private UUID locationId;
}