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
/** Domain model: Announcement. Pure POJO — no framework dependencies. */
public class Announcement {
    private UUID tenantId;


    private UUID announcementId;

    private Event event;

    private Session session;

    private UUID authorId;

    private String title;

    private String content;

    private LocalDateTime publishedAt;

    private Boolean isPinned;

    private String type;

    private UUID locationId;
}